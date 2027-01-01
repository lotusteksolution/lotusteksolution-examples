package com.example.orders;

import java.math.BigDecimal;
import java.util.List;

/** coupon is null when the customer did not use one. */
public record Order(int id, String customer, Status status, BigDecimal total, String coupon) {

    public enum Status { PAID, CANCELLED }

    public boolean isPaid() {
        return status == Status.PAID;
    }

    /** Bob has one order, and it is cancelled. Keep an eye on him. */
    public static List<Order> samples() {
        return List.of(
                new Order(1, "Cid", Status.PAID, new BigDecimal("12.50"), null),
                new Order(2, "Bob", Status.CANCELLED, new BigDecimal("59.90"), null),
                new Order(3, "Ann", Status.PAID, new BigDecimal("30.00"), "SPRING"),
                new Order(4, "Ann", Status.PAID, new BigDecimal("20.00"), null));
    }
}
