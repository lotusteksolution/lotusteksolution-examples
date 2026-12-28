package com.example.clients;

import org.springframework.web.reactive.function.client.WebClient;

/** The fixed version: main() waits for the response. */
public class BlockInMain {

    public static void main(String[] args) {
        WebClient webClient = WebClient.create(args[0]);

        String body = webClient.get()
                .uri("/products/1")
                .retrieve()
                .bodyToMono(String.class)
                .block();

        System.out.println(body);
    }
}
