package com.example.awsconfig;

import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/config")
public class ConfigController {

    private final ParameterStoreService parameters;
    private final JdbcTemplate jdbc;

    public ConfigController(ParameterStoreService parameters, JdbcTemplate jdbc) {
        this.parameters = parameters;
        this.jdbc = jdbc;
    }

    @GetMapping("/feature/new-checkout")
    public Map<String, Boolean> newCheckout() {
        String value = parameters.get("/myapp/feature/newCheckout");
        return Map.of("newCheckoutEnabled", Boolean.parseBoolean(value));
    }

    // Proves the secret works without ever returning it
    @GetMapping("/db-check")
    public Map<String, Boolean> dbCheck() {
        Integer one = jdbc.queryForObject("SELECT 1", Integer.class);
        return Map.of("databaseLoginWorks", one != null && one == 1);
    }
}
