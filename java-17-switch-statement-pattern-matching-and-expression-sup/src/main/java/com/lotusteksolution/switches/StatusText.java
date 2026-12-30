package com.lotusteksolution.switches;

public class StatusText {

    public static String describe(OrderStatus status) {
        return switch (status) {
            case NEW, PAID -> "We are preparing your order";
            case SHIPPED -> "Your order is on its way";
            case DELIVERED -> "Your order has arrived";
            case CANCELLED -> "Your order was cancelled";
        };
    }

    public static int daysLeft(OrderStatus status, boolean express) {
        return switch (status) {
            case NEW, PAID -> {
                int packing = 1;
                int transport = express ? 1 : 4;
                yield packing + transport;
            }
            case SHIPPED -> express ? 1 : 4;
            case DELIVERED, CANCELLED -> 0;
        };
    }
}
