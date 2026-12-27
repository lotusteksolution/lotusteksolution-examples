package com.lotustek.openmodels;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Catches the opencode.json mistakes that bite people after leaving Claude Code:
 * pasted API keys, local URLs without /v1, unknown models, no privacy routing
 * and a wide-open shell.
 */
public class OpencodeConfigCheck {

    private final JsonMapper mapper = JsonMapper.builder().build();

    public List<String> check(String json) {
        JsonNode root = mapper.readTree(json);
        List<String> problems = new ArrayList<>();
        JsonNode providers = root.path("providers");

        for (Map.Entry<String, JsonNode> entry : providers.properties()) {
            String id = entry.getKey();
            JsonNode settings = entry.getValue().path("settings");

            String apiKey = settings.path("apiKey").asString("");
            if (!apiKey.isEmpty() && !apiKey.startsWith("{env:") && !apiKey.startsWith("{file:")) {
                problems.add(id + ": apiKey is a literal secret, use {env:...} or {file:...}");
            }

            String baseUrl = settings.path("baseURL").asString("");
            if (!baseUrl.isEmpty() && !baseUrl.replaceAll("/+$", "").endsWith("/v1")) {
                problems.add(id + ": baseURL must end with /v1 (got " + baseUrl + ")");
            }
        }

        JsonNode routing = providers.path("openrouter").path("body").path("provider");
        if (!"deny".equals(routing.path("data_collection").asString(""))
                && !routing.path("zdr").asBoolean(false)) {
            problems.add("openrouter: no data_collection=deny or zdr=true, prompts may be retained");
        }

        String model = root.path("model").asString("");
        int slash = model.indexOf('/');
        if (slash < 0) {
            problems.add("model must look like provider/model (got '" + model + "')");
        } else {
            String providerId = model.substring(0, slash);
            String modelId = model.substring(slash + 1);
            JsonNode declared = providers.path(providerId).path("models");
            if (!"openrouter".equals(providerId) && !declared.has(modelId)) {
                problems.add("model " + model + " is not declared under providers." + providerId + ".models");
            }
        }

        if (!asksBeforeShell(root.path("permissions"))) {
            problems.add("permissions: shell commands run without asking");
        }
        return problems;
    }

    /** Last matching rule wins, so look at the last shell rule with resource "*". */
    private boolean asksBeforeShell(JsonNode permissions) {
        String effect = "allow";
        for (JsonNode rule : permissions) {
            String action = rule.path("action").asString("");
            boolean coversShell = action.equals("shell") || action.equals("*");
            if (coversShell && rule.path("resource").asString("").equals("*")) {
                effect = rule.path("effect").asString("allow");
            }
        }
        return !effect.equals("allow");
    }
}
