package com.example.clients;

import org.springframework.web.reactive.function.client.WebClient;

/** The WebClient example found in many tutorials. It prints nothing. */
public class SubscribeInMain {

    public static void main(String[] args) {
        WebClient webClient = WebClient.create(args[0]);

        webClient.get()
                .uri("/products/1")
                .retrieve()
                .bodyToMono(String.class)
                .subscribe(System.out::println);

        // main() ends here, before the response arrives
    }
}
