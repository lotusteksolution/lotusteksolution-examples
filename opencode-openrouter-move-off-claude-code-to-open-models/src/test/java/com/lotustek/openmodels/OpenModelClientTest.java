package com.lotustek.openmodels;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.headerDoesNotExist;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class OpenModelClientTest {

    private static final String REPLY = """
            {"choices":[{"message":{"role":"assistant","content":"pong"}}]}
            """;

    @Test
    void openRouterGetsKeyModelAndPrivacyRouting() {
        var props = new OpenModelProperties(
                "https://openrouter.ai/api/v1", "sk-or-test", "deepseek/deepseek-v4.1-flash",
                new OpenModelProperties.Routing(true, "deny"));
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();

        server.expect(requestTo("https://openrouter.ai/api/v1/chat/completions"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer sk-or-test"))
                .andExpect(jsonPath("$.model").value("deepseek/deepseek-v4.1-flash"))
                .andExpect(jsonPath("$.provider.zdr").value(true))
                .andExpect(jsonPath("$.provider.data_collection").value("deny"))
                .andRespond(withSuccess(REPLY, MediaType.APPLICATION_JSON));

        String answer = new OpenModelClient(builder, props).ask("Reply with the single word: pong");

        assertThat(answer).isEqualTo("pong");
        server.verify();
    }

    @Test
    void localServerGetsSameRequestWithoutKeyOrRouting() {
        var props = new OpenModelProperties("http://127.0.0.1:8080/v1", "", "qwen4-35b-a3b", null);
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();

        server.expect(requestTo("http://127.0.0.1:8080/v1/chat/completions"))
                .andExpect(headerDoesNotExist(HttpHeaders.AUTHORIZATION))
                .andExpect(jsonPath("$.model").value("qwen4-35b-a3b"))
                .andExpect(jsonPath("$.provider").doesNotExist())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andRespond(withSuccess(REPLY, MediaType.APPLICATION_JSON));

        String answer = new OpenModelClient(builder, props).ask("Reply with the single word: pong");

        assertThat(answer).isEqualTo("pong");
        server.verify();
    }
}
