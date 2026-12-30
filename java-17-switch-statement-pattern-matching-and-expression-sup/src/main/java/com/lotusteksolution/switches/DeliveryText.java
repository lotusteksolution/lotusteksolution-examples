package com.lotusteksolution.switches;

public class DeliveryText {

    public static String describe(Delivery delivery) {
        return delivery.match(
                courier -> "Courier to " + courier.address(),
                pickup -> "Collect at " + pickup.store(),
                download -> "Download from " + download.url());
    }
}
