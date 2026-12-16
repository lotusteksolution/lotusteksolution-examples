package com.lotusteksolution.toolconfirmation;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

@Service
public class OrderService {

    private final Map<String, String> statusById = new ConcurrentHashMap<>(Map.of(
            "A-100", "PROCESSING",
            "A-200", "PROCESSING",
            "A-300", "PROCESSING"));

    public String status(String orderId) {
        String status = statusById.get(orderId);
        if (status == null) {
            throw new IllegalArgumentException("Unknown order: " + orderId);
        }
        return status;
    }

    public String cancel(String orderId) {
        status(orderId);
        statusById.put(orderId, "CANCELLED");
        return "Order " + orderId + " is cancelled";
    }
}
