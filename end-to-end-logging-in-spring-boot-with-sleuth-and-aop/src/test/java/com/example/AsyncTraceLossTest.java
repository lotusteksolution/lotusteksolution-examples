package com.example;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

import com.example.users.NewUser;
import com.example.users.UserService;

/** Shows what happens with Spring Boot's default: @Async work starts a new, unrelated trace. */
@SpringBootTest(webEnvironment = WebEnvironment.NONE, properties = "spring.task.execution.propagate-context=false")
@ExtendWith(OutputCaptureExtension.class)
class AsyncTraceLossTest {

    @Autowired
    UserService userService;

    @Test
    void withoutContextPropagationTheMailerGetsADifferentTraceId(CapturedOutput output) {
        userService.register(new NewUser("Alice", "alice@example.com", "s3cret-pass"));
        await().atMost(Duration.ofSeconds(5))
                .until(() -> output.getOut().contains("<-- WelcomeMailer.sendWelcome"));

        String serviceLine = EndToEndLoggingTest.linesWith(output, "--> UserService.").get(0);
        String mailerLine = EndToEndLoggingTest.linesWith(output, "--> WelcomeMailer.").get(0);

        assertThat(EndToEndLoggingTest.traceId(mailerLine)).isNotEqualTo(EndToEndLoggingTest.traceId(serviceLine));
    }
}
