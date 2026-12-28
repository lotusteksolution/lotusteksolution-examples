package com.example.clients;

public record ProductPage(Product product, Price price, Stock stock) {

    public record Product(long id, String name) {}

    public record Price(double amount, String currency) {}

    public record Stock(int available) {}
}
