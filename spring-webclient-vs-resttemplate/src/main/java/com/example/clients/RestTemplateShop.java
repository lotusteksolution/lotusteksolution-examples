package com.example.clients;

import com.example.clients.ProductPage.Price;
import com.example.clients.ProductPage.Product;
import com.example.clients.ProductPage.Stock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@SuppressWarnings("removal")
public class RestTemplateShop {

    private final RestTemplate restTemplate;
    private final String apiUrl;

    RestTemplateShop(RestTemplate restTemplate, @Value("${shop.api-url}") String apiUrl) {
        this.restTemplate = restTemplate;
        this.apiUrl = apiUrl;
    }

    public ProductPage load(long id) {
        // Each line waits for the one before it
        Product product = restTemplate.getForObject(apiUrl + "/products/{id}", Product.class, id);
        Price price = restTemplate.getForObject(apiUrl + "/prices/{id}", Price.class, id);
        Stock stock = restTemplate.getForObject(apiUrl + "/stock/{id}", Stock.class, id);
        return new ProductPage(product, price, stock);
    }
}
