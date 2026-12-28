package com.example.shop.order;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/orders")
public class OrderController {

    record Order(long id, long userId, String product, int price) {}

    record OrderView(long id, String product, String price, String customer) {}

    private static final List<Order> ORDERS = List.of(
            new Order(101, 1, "Keyboard", 80),
            new Order(102, 2, "Monitor", 240));

    private final UserDirectory userDirectory;
    private final String currency;

    public OrderController(UserDirectory userDirectory, @Value("${shop.currency}") String currency) {
        this.userDirectory = userDirectory;
        this.currency = currency;
    }

    @GetMapping
    public List<OrderView> getOrders() {
        Map<Long, String> names = userDirectory.namesById();
        return ORDERS.stream()
                .map(order -> new OrderView(order.id(), order.product(), order.price() + " " + currency,
                        names.getOrDefault(order.userId(), "unavailable")))
                .toList();
    }
}
