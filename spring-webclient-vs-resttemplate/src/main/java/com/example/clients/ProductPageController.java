package com.example.clients;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
public class ProductPageController {

    private final RestClientShop restClientShop;
    private final WebClientShop webClientShop;

    ProductPageController(RestClientShop restClientShop, WebClientShop webClientShop) {
        this.restClientShop = restClientShop;
        this.webClientShop = webClientShop;
    }

    @GetMapping("/blocking/{id}")
    ProductPage blocking(@PathVariable long id) {
        return restClientShop.load(id);
    }

    // Return the Mono. Spring MVC subscribes to it and frees the request thread.
    @GetMapping("/parallel/{id}")
    Mono<ProductPage> parallel(@PathVariable long id) {
        return webClientShop.load(id);
    }
}
