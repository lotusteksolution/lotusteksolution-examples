package com.lotusteksolution.switches;

/** The "before" code. It compiles without a warning and has two bugs. */
public class LegacyStatusText {

    public static String describe(OrderStatus status) {
        String text = "";
        switch (status) {
            case NEW:
            case PAID:
                text = "We are preparing your order";
                break;
            case SHIPPED:
                text = "Your order is on its way";
                // Bug 1: no break, so SHIPPED falls through
            case DELIVERED:
                text = "Your order has arrived";
                break;
            // Bug 2: nobody handled CANCELLED
        }
        return text;
    }
}
