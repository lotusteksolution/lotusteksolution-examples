package com.example.shop;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

@Service
public class PointsService {

    private final Map<String, Integer> points = new ConcurrentHashMap<>();

    @EventListener
    public void award(OrderPlaced event) {
        Order order = event.order();
        points.merge(order.customer(), order.total().intValue(), Integer::sum);
    }

    public int pointsOf(String customer) {
        return points.getOrDefault(customer, 0);
    }
}
