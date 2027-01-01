package com.example.orders;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/orders")
public class OrderPageController {

    private final OrderService orders;

    public OrderPageController(OrderService orders) {
        this.orders = orders;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("orders", orders.findAll());
        return "orders";
    }

    @GetMapping("/{id}")
    public String show(@PathVariable long id, Model model) {
        model.addAttribute("order", orders.find(id));
        return "order";
    }

    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable long id) {
        orders.cancel(id);
        return "redirect:/orders/" + id;
    }
}
