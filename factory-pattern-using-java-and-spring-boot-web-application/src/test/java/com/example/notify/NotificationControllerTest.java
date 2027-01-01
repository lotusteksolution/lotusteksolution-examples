package com.example.notify;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

@SpringBootTest
@AutoConfigureMockMvc
class NotificationControllerTest {

    @Autowired
    MockMvcTester mvc;

    @ParameterizedTest
    @CsvSource({
            "email, EMAIL, Email from noreply@example.com to ann",
            "sms,   SMS,   SMS to ann",
            "Push,  PUSH,  Push to device ann"
    })
    void picksTheSenderFromTheUrl(String path, String channel, String detail) {
        MvcTestResult result = post(path);

        assertThat(result).hasStatusOk();
        assertThat(result).bodyJson().extractingPath("$.channel").isEqualTo(channel);
        assertThat(result).bodyJson().extractingPath("$.detail").isEqualTo(detail);
    }

    @Test
    void unknownChannelIsA400ThatListsTheChoices() {
        MvcTestResult result = post("fax");

        assertThat(result).hasStatus(400);
        assertThat(result).bodyJson().isStrictlyEqualTo("""
                {
                  "title": "Bad Request",
                  "status": 400,
                  "detail": "Unknown channel: fax",
                  "supported": ["EMAIL", "SMS", "PUSH"]
                }
                """);
    }

    private MvcTestResult post(String channel) {
        return mvc.post().uri("/notify/{channel}", channel)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"to": "ann", "message": "Your order shipped"}
                        """)
                .exchange();
    }
}
