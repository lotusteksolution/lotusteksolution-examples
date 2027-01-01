package com.example.orders;

public record Order(long id, String item, Status status) {

    public enum Status { PAID, SHIPPED, CANCELLED }
}
