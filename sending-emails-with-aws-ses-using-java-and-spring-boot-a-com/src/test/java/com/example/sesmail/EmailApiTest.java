package com.example.sesmail;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class EmailApiTest {

    static final FakeSes ses = new FakeSes();

    @DynamicPropertySource
    static void useFakeSes(DynamicPropertyRegistry registry) {
        registry.add("app.ses.endpoint", ses::endpoint);
    }

    @Autowired
    MockMvc mvc;

    @Autowired
    InvoiceMailer invoiceMailer;

    @BeforeEach
    void reset() {
        ses.reset();
    }

    @AfterAll
    static void stop() {
        ses.close();
    }

    @Test
    void returnsTheMessageIdWhenSesAcceptsTheEmail() throws Exception {
        sendHello("reader@example.com")
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.messageId").value("fake-message-id"));

        String sent = ses.requests().get(0);
        assertThat(JsonPath.<String>read(sent, "$.FromEmailAddress")).isEqualTo("verified.sender@example.com");
        assertThat(JsonPath.<String>read(sent, "$.Destination.ToAddresses[0]")).isEqualTo("reader@example.com");
        assertThat(JsonPath.<String>read(sent, "$.Content.Simple.Subject.Data")).isEqualTo("Hello");
    }

    @Test
    void doesNotClaimSuccessWhenSesRejectsTheEmail() throws Exception {
        ses.nextFailsWith(400, "MessageRejected", "Email address is not verified.");

        sendHello("reader@example.com")
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.detail").value("The email provider did not confirm the email"));
    }

    @Test
    void rejectsABadAddressBeforeCallingSes() throws Exception {
        sendHello("not-an-address").andExpect(status().isBadRequest());

        assertThat(ses.requests()).isEmpty();
    }

    @Test
    void sendsHtmlTextAndAttachment() {
        byte[] pdf = "pretend this is a PDF".getBytes(StandardCharsets.UTF_8);

        invoiceMailer.sendInvoice("reader@example.com", "Ann <b>", "42", pdf);

        String sent = ses.requests().get(0);
        assertThat(JsonPath.<String>read(sent, "$.Content.Simple.Body.Text.Data")).contains("Ann <b>");
        assertThat(JsonPath.<String>read(sent, "$.Content.Simple.Body.Html.Data")).contains("Ann &lt;b&gt;");
        assertThat(JsonPath.<String>read(sent, "$.Content.Simple.Attachments[0].FileName")).isEqualTo("invoice-42.pdf");
        String raw = JsonPath.read(sent, "$.Content.Simple.Attachments[0].RawContent");
        assertThat(Base64.getDecoder().decode(raw)).isEqualTo(pdf);
    }

    private ResultActions sendHello(String to) throws Exception {
        return mvc.perform(post("/api/email/send")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"to": "%s", "subject": "Hello", "text": "Sent with SES"}
                        """.formatted(to)));
    }
}
