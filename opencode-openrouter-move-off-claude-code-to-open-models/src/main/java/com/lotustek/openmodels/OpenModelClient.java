package com.lotustek.openmodels;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

/**
 * Sends the same request OpenCode sends: POST {baseUrl}/chat/completions.
 * Only the base URL, key, model and routing change between providers.
 */
public class OpenModelClient {

    private final RestClient restClient;
    private final OpenModelProperties props;

    public OpenModelClient(RestClient.Builder builder, OpenModelProperties props) {
        this.props = props;
        RestClient.Builder b = builder.baseUrl(props.baseUrl());
        if (props.hasApiKey()) {
            b.defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + props.apiKey());
        }
        this.restClient = b.build();
    }

    public String ask(String prompt) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", props.model());
        body.put("messages", List.of(Map.of("role", "user", "content", prompt)));
        if (props.routing() != null) {
            Map<String, Object> provider = new LinkedHashMap<>();
            provider.put("zdr", props.routing().zdr());
            provider.put("data_collection", props.routing().dataCollection());
            body.put("provider", provider);
        }

        ChatResponse response = restClient.post()
                .uri("/chat/completions")
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(ChatResponse.class);

        if (response == null || response.choices() == null || response.choices().isEmpty()) {
            throw new IllegalStateException("No choices returned by " + props.baseUrl());
        }
        return response.choices().get(0).message().content();
    }

    public record ChatResponse(List<Choice> choices) {
    }

    public record Choice(Message message) {
    }

    public record Message(String role, String content) {
    }
}
