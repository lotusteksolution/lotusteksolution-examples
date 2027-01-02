package com.lotusteksolution.upgrade;

import org.springframework.boot.rabbitmq.autoconfigure.RabbitProperties;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.Map;

@RestController
@RequestMapping("/api/status")
public class UpgradeStatusController {

    private final RabbitProperties rabbitProperties;

    public UpgradeStatusController(RabbitProperties rabbitProperties) {
        this.rabbitProperties = rabbitProperties;
    }

    @GetMapping
    public Map<String, Object> status() {
        String publicUrl = ServletUriComponentsBuilder.fromCurrentRequest().toUriString();
        return Map.of(
                "publicUrl", publicUrl,
                "rabbitHost", rabbitProperties.getHost(),
                "rabbitPort", rabbitProperties.getPort()
        );
    }
}
