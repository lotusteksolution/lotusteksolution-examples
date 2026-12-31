package com.example.logging;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.util.List;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import com.example.users.NewUser;

class LogValuesTest {

    private final JsonMapper appMapper = JsonMapper.builder().build();
    private final LogValues logValues = new LogValues(appMapper);

    static class Node {
        public Node next = this;
    }

    @Test
    void masksInLogsButNotInTheApiMapper() {
        NewUser user = new NewUser("Alice", "alice@example.com", "s3cret-pass");

        assertThat(logValues.describe(user)).contains("\"password\":\"***\"").doesNotContain("s3cret-pass");
        assertThat(appMapper.writeValueAsString(user)).contains("s3cret-pass");
    }

    @Test
    void streamsAndListsAreNeverSerialized() {
        assertThat(logValues.describe(new ByteArrayInputStream(new byte[3]))).isEqualTo("ByteArrayInputStream");
        assertThat(logValues.describe(List.of(1, 2, 3))).endsWith("(size=3)");
    }

    @Test
    void circularObjectsDoNotBreakTheCall() {
        assertThat(logValues.describe(new Node())).isEqualTo("Node(not serializable)");
    }

    @Test
    void newlinesInUserInputCannotFakeALogLine() {
        assertThat(logValues.describe("Alice\nERROR fake line")).isEqualTo("\"Alice\\nERROR fake line\"");
    }
}
