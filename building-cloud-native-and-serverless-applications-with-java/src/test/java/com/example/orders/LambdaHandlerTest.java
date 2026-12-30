package com.example.orders;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import com.example.naive.NaiveApplication;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.skyscreamer.jsonassert.JSONAssert;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.cloud.function.adapter.aws.FunctionInvoker;

@ExtendWith(OutputCaptureExtension.class)
class LambdaHandlerTest {

    @AfterEach
    void clearProperties() {
        System.clearProperty("MAIN_CLASS");
        System.clearProperty("orders.store");
        System.clearProperty("spring.cloud.function.definition");
    }

    @Test
    void onlyTheBadMessageGoesBackToTheQueue(CapturedOutput logs) throws Exception {
        System.setProperty("MAIN_CLASS", OrdersApplication.class.getName());
        System.setProperty("orders.store", "memory");

        String response = invokeWithSqsEvent();

        JSONAssert.assertEquals("""
                {"batchItemFailures":[{"itemIdentifier":"msg-2"}]}""", response, true);
        assertThat(logs).contains("order A-1 saved", "order A-3 saved")
                .doesNotContain("receiptHandle");
    }

    @Test
    void stringFunctionGetsTheWholeEnvelopeNotTheMessage() throws Exception {
        System.setProperty("MAIN_CLASS", NaiveApplication.class.getName());
        System.setProperty("spring.cloud.function.definition", "processMessage");

        String response = invokeWithSqsEvent();

        assertThat(response).contains("RECORDS", "RECEIPTHANDLE", "MSG-1", "MSG-2", "MSG-3");
    }

    private String invokeWithSqsEvent() throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (InputStream event = getClass().getResourceAsStream("/sqs-event.json")) {
            new FunctionInvoker().handleRequest(event, output, null);
        }
        return output.toString(StandardCharsets.UTF_8);
    }
}
