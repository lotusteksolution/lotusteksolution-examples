package com.lotusteksolution.toolconfirmation;

import static com.lotusteksolution.toolconfirmation.ScriptedChatModel.call;
import static com.lotusteksolution.toolconfirmation.ScriptedChatModel.calls;
import static com.lotusteksolution.toolconfirmation.ScriptedChatModel.text;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

@SpringBootTest(properties = { "spring.ai.model.chat=none", "spring.ai.openai.api-key=not-used" })
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ToolConfirmationTest {

    @TestConfiguration
    static class Config {

        @Bean
        ScriptedChatModel chatModel() {
            return new ScriptedChatModel();
        }
    }

    @Autowired
    ScriptedChatModel model;

    @Autowired
    SupportAssistant assistant;

    @Autowired
    MockMvc mockMvc;

    @MockitoSpyBean
    OrderService orders;

    @Test
    void readOnlyToolRunsWithoutAsking() {
        model.script(calls(call("call_1", "orderStatus", "A-100")), text("It is being processed."));

        ChatReply reply = assistant.ask("anna", "Where is order A-100?");

        assertThat(reply.answer()).isEqualTo("It is being processed.");
        assertThat(reply.approvalId()).isNull();
        verify(orders).status("A-100");
    }

    @Test
    void cancelWaitsForTheUserAndRunsAfterApproval() {
        model.script(calls(call("call_1", "cancelOrder", "A-100")), text("Done."));

        ChatReply paused = assistant.ask("anna", "Cancel order A-100");

        assertThat(paused.answer()).isNull();
        assertThat(paused.pendingCalls()).containsExactly(
                new ChatReply.PendingCall("call_1", "cancelOrder", "{\"orderId\":\"A-100\"}"));
        verify(orders, never()).cancel(anyString());

        ChatReply resumed = assistant.decide("anna", paused.approvalId(), Set.of("call_1"));

        assertThat(resumed.answer()).isEqualTo("Done.");
        verify(orders).cancel("A-100");
        assertThat(lastToolResults()).singleElement().asString().contains("Order A-100 is cancelled");
    }

    @Test
    void deniedCallNeverRunsAndTheModelIsTold() {
        model.script(calls(call("call_1", "cancelOrder", "A-100")), text("I left the order as it is."));

        ChatReply paused = assistant.ask("anna", "Cancel order A-100");
        ChatReply resumed = assistant.decide("anna", paused.approvalId(), Set.of());

        assertThat(resumed.answer()).isEqualTo("I left the order as it is.");
        verify(orders, never()).cancel(anyString());
        assertThat(lastToolResults()).containsExactly("The user declined this. Do not try it again.");
    }

    @Test
    void oneSensitiveCallPausesTheWholeReply() {
        model.script(
                calls(call("call_1", "orderStatus", "A-100"),
                        call("call_2", "cancelOrder", "A-100"),
                        call("call_3", "cancelOrder", "A-200")),
                text("Cancelled one of them."));

        ChatReply paused = assistant.ask("anna", "Check A-100, then cancel A-100 and A-200");

        verify(orders, never()).status(anyString());
        assertThat(paused.pendingCalls()).extracting(ChatReply.PendingCall::key)
                .containsExactly("call_2", "call_3");

        assistant.decide("anna", paused.approvalId(), Set.of("call_3"));

        verify(orders, never()).cancel("A-100");
        verify(orders).cancel("A-200");
        assertThat(lastToolResults()).hasSize(3);
    }

    @Test
    void approvalWorksOnceAndOnlyForItsOwner() {
        model.script(calls(call("call_1", "cancelOrder", "A-100")), text("Done."));
        String approvalId = assistant.ask("anna", "Cancel order A-100").approvalId();

        assertThatThrownBy(() -> assistant.decide("ben", approvalId, Set.of("call_1")))
                .isInstanceOf(ResponseStatusException.class);
        verify(orders, never()).cancel(anyString());

        assistant.decide("anna", approvalId, Set.of("call_1"));

        assertThatThrownBy(() -> assistant.decide("anna", approvalId, Set.of("call_1")))
                .isInstanceOf(ResponseStatusException.class);
        verify(orders, times(1)).cancel("A-100");
    }

    @Test
    void perToolLimitStillAppliesToApprovedCalls() {
        model.script(calls(
                call("call_1", "cancelOrder", "A-100"),
                call("call_2", "cancelOrder", "A-200"),
                call("call_3", "cancelOrder", "A-300")));

        ChatReply paused = assistant.ask("anna", "Cancel everything");
        ChatReply stopped = assistant.decide("anna", paused.approvalId(), Set.of("call_1", "call_2", "call_3"));

        assertThat(stopped.answer()).contains("cancelOrder");
        verify(orders).cancel("A-100");
        verify(orders).cancel("A-200");
        verify(orders, never()).cancel("A-300");
    }

    @Test
    void defaultLimitStopsARunawayLoopAfter40Calls() {
        model.script(calls(call("call_1", "orderStatus", "A-100")));

        ChatReply stopped = assistant.ask("anna", "Where is order A-100?");

        assertThat(stopped.answer()).contains("orderStatus");
        verify(orders, times(40)).status("A-100");
    }

    @Test
    void worksOverHttp() throws Exception {
        model.script(calls(call("call_1", "cancelOrder", "A-100")), text("Done."));
        MockHttpSession session = new MockHttpSession();

        String body = mockMvc.perform(post("/chat").session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"Cancel order A-100\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pendingCalls[0].tool").value("cancelOrder"))
                .andReturn().getResponse().getContentAsString();
        String approvalId = com.jayway.jsonpath.JsonPath.read(body, "$.approvalId");

        mockMvc.perform(post("/approvals/" + approvalId)
                        .session(new MockHttpSession())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"approved\":[\"call_1\"]}"))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/approvals/" + approvalId).session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"approved\":[\"call_1\"]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answer").value("Done."));
        verify(orders).cancel("A-100");
    }

    private List<String> lastToolResults() {
        List<Message> messages = model.prompts.get(model.prompts.size() - 1).getInstructions();
        ToolResponseMessage last = (ToolResponseMessage) messages.get(messages.size() - 1);
        return last.getResponses().stream().map(ToolResponseMessage.ToolResponse::responseData).toList();
    }
}
