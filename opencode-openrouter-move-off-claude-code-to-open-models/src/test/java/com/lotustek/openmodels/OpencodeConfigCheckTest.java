package com.lotustek.openmodels;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

class OpencodeConfigCheckTest {

    private final OpencodeConfigCheck check = new OpencodeConfigCheck();

    @Test
    void shippedConfigHasNoProblems() throws Exception {
        String json = Files.readString(Path.of("opencode.json"));

        assertThat(check.check(json)).isEmpty();
    }

    @Test
    void typicalFirstAttemptIsFlagged() {
        String json = """
                {
                  "model": "local/qwen4-35b",
                  "providers": {
                    "local": {
                      "package": "@opencode/ai/providers/openai-compatible",
                      "settings": {
                        "baseURL": "http://127.0.0.1:8080",
                        "apiKey": "sk-or-v1-abc123"
                      },
                      "models": { "qwen4-35b-a3b": { "name": "Qwen4-35B-A3B" } }
                    }
                  }
                }
                """;

        List<String> problems = check.check(json);

        assertThat(problems).containsExactly(
                "local: apiKey is a literal secret, use {env:...} or {file:...}",
                "local: baseURL must end with /v1 (got http://127.0.0.1:8080)",
                "openrouter: no data_collection=deny or zdr=true, prompts may be retained",
                "model local/qwen4-35b is not declared under providers.local.models",
                "permissions: shell commands run without asking");
    }

    @Test
    void lastMatchingShellRuleWins() {
        String json = """
                {
                  "model": "openrouter/moonshotai/kimi-k3",
                  "providers": { "openrouter": { "body": { "provider": { "zdr": true } } } },
                  "permissions": [
                    { "action": "shell", "resource": "*", "effect": "ask" },
                    { "action": "*", "resource": "*", "effect": "allow" }
                  ]
                }
                """;

        assertThat(check.check(json)).containsExactly("permissions: shell commands run without asking");
    }
}
