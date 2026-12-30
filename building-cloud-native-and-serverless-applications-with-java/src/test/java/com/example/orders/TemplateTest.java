package com.example.orders;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.yaml.snakeyaml.Yaml;

class TemplateTest {

    @Test
    void queueAndFunctionSettingsAgree() throws IOException {
        Map<String, Object> template = new Yaml().load(Files.readString(Path.of("template.yaml")));

        int timeout = (int) at(template, "Resources", "OrdersFunction", "Properties", "Timeout");
        int visibility = (int) at(template, "Resources", "OrdersQueue", "Properties", "VisibilityTimeout");
        Object responseTypes = at(template, "Resources", "OrdersFunction", "Properties",
                "Events", "Orders", "Properties", "FunctionResponseTypes");

        assertThat(visibility).isGreaterThanOrEqualTo(6 * timeout);
        assertThat(responseTypes).isEqualTo(List.of("ReportBatchItemFailures"));
    }

    private static Object at(Object node, String... path) {
        for (String key : path) {
            node = ((Map<?, ?>) node).get(key);
        }
        return node;
    }
}
