package com.example.clients;

import com.example.clients.ProductPage.Price;
import com.example.clients.ProductPage.Product;
import com.example.clients.ProductPage.Stock;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class RestClientShop {

    private final RestClient restClient;

    RestClientShop(RestClient restClient) {
        this.restClient = restClient;
    }

    public ProductPage load(long id) {
        return new ProductPage(
                get("/products/{id}", id, Product.class),
                get("/prices/{id}", id, Price.class),
                get("/stock/{id}", id, Stock.class));
    }

    private <T> T get(String path, long id, Class<T> type) {
        return restClient.get().uri(path, id).retrieve().body(type);
    }
}
