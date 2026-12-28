package com.example.clients;

import com.example.clients.ProductPage.Price;
import com.example.clients.ProductPage.Product;
import com.example.clients.ProductPage.Stock;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class WebClientShop {

    private final WebClient webClient;

    WebClientShop(WebClient webClient) {
        this.webClient = webClient;
    }

    public Mono<ProductPage> load(long id) {
        // Nothing is sent yet: these are descriptions of three requests
        Mono<Product> product = get("/products/{id}", id, Product.class);
        Mono<Price> price = get("/prices/{id}", id, Price.class);
        Mono<Stock> stock = get("/stock/{id}", id, Stock.class);

        // On subscribe, all three go out together
        return Mono.zip(product, price, stock)
                .map(all -> new ProductPage(all.getT1(), all.getT2(), all.getT3()));
    }

    public Flux<String> priceTicks() {
        return webClient.get().uri("/ticks").retrieve().bodyToFlux(String.class);
    }

    private <T> Mono<T> get(String path, long id, Class<T> type) {
        return webClient.get().uri(path, id).retrieve().bodyToMono(type);
    }
}
