package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.AbstractConstruct;
import org.yaml.snakeyaml.constructor.SafeConstructor;
import org.yaml.snakeyaml.nodes.Node;
import org.yaml.snakeyaml.nodes.ScalarNode;

class TemplateTest {

    private Map<String, Object> template;

    @BeforeEach
    void loadTemplate() throws IOException {
        try (Reader reader = Files.newBufferedReader(Path.of("template.yaml"))) {
            template = new Yaml(new CloudFormationTags()).load(reader);
        }
    }

    @Test
    void triggerAcceptsPartialBatchResponses() {
        assertEquals(List.of("ReportBatchItemFailures"),
                at("Resources", "OrderFunction", "Properties", "Events", "Orders", "Properties",
                        "FunctionResponseTypes"));
    }

    @Test
    void visibilityTimeoutIsAtLeastSixTimesTheFunctionTimeout() {
        int functionTimeout = (int) at("Resources", "OrderFunction", "Properties", "Timeout");
        int visibilityTimeout = (int) at("Resources", "OrdersQueue", "Properties", "VisibilityTimeout");

        assertTrue(visibilityTimeout >= 6 * functionTimeout);
    }

    @Test
    void handlerNamePointsToARealMethod() throws ReflectiveOperationException {
        String[] handler = ((String) at("Resources", "OrderFunction", "Properties", "Handler")).split("::");

        assertEquals(SqsEventHandler.class, Class.forName(handler[0]));
        assertEquals("handleRequest", handler[1]);
    }

    private Object at(String... path) {
        Object value = template;
        for (String key : path) {
            value = ((Map<?, ?>) value).get(key);
        }
        return value;
    }

    /** Reads !Ref and !GetAtt as plain text. */
    private static class CloudFormationTags extends SafeConstructor {
        CloudFormationTags() {
            super(new LoaderOptions());
            yamlMultiConstructors.put("!", new AbstractConstruct() {
                @Override
                public Object construct(Node node) {
                    return ((ScalarNode) node).getValue();
                }
            });
        }
    }
}
