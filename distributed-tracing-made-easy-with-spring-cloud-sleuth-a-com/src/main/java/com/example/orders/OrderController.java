package com.example.orders;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;

@RestController
class OrderController {

    private static final Logger log = LoggerFactory.getLogger(OrderController.class);

    private final RestClient stockClient;
    private final RestTemplate tracedRestTemplate;
    private final RestTemplate untracedRestTemplate;
    private final ReceiptSender receiptSender;
    private final String stockUrl;

    OrderController(RestClient stockClient, RestTemplate tracedRestTemplate,
            RestTemplate untracedRestTemplate, ReceiptSender receiptSender,
            @Value("${stock.url}") String stockUrl) {
        this.stockClient = stockClient;
        this.tracedRestTemplate = tracedRestTemplate;
        this.untracedRestTemplate = untracedRestTemplate;
        this.receiptSender = receiptSender;
        this.stockUrl = stockUrl;
    }

    @GetMapping("/orders/{sku}")
    String order(@PathVariable String sku) {
        log.info("Ordering {}", sku);
        Integer left = stockClient.get().uri("/stock/{sku}", sku).retrieve().body(Integer.class);
        receiptSender.send(sku);
        return "Ordered " + sku + ", " + left + " left";
    }

    @GetMapping("/template/{sku}")
    String orderWithTemplate(@PathVariable String sku) {
        return "Left: " + tracedRestTemplate.getForObject(stockUrl + "/stock/{sku}", Integer.class, sku);
    }

    @GetMapping("/broken/{sku}")
    String orderWithBrokenTrace(@PathVariable String sku) {
        return "Left: " + untracedRestTemplate.getForObject(stockUrl + "/stock/{sku}", Integer.class, sku);
    }
}
