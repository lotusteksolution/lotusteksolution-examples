package com.example.sales;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

  private final OrderRepository orders;
  private final OrderStream stream;

  public OrderController(OrderRepository orders, OrderStream stream) {
    this.orders = orders;
    this.stream = stream;
  }

  @GetMapping
  public List<Order> list(@RequestParam(defaultValue = "365") int days) {
    return orders.findLastDays(days);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public Order add(@Valid @RequestBody NewOrder newOrder) {
    var order = orders.add(newOrder)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown product"));
    stream.publish(order);
    return order;
  }

  @GetMapping(path = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
  public SseEmitter stream() {
    return stream.connect();
  }
}
