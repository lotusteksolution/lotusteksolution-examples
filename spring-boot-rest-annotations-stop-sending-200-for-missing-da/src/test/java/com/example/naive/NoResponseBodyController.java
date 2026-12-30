package com.example.naive;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class NoResponseBodyController {

    @GetMapping("/naive/view")
    public NaiveProduct treatedAsAView() {
        return new NaiveProduct(1L, "Laptop", 1200.00);
    }

    @GetMapping("/naive/json")
    @ResponseBody
    public NaiveProduct writtenAsJson() {
        return new NaiveProduct(1L, "Laptop", 1200.00);
    }
}
