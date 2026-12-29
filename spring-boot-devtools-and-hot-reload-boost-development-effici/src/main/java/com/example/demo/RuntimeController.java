package com.example.demo;

import java.util.UUID;

import org.springframework.context.ApplicationContext;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RuntimeController {

    // A new value every time Spring creates this bean, so it changes on every restart
    private final String contextId = UUID.randomUUID().toString();

    @GetMapping("/runtime")
    public RuntimeInfo runtime() {
        return new RuntimeInfo(
                ProcessHandle.current().pid(),
                contextId,
                loaderOf(RuntimeController.class),
                loaderOf(ApplicationContext.class));
    }

    private static String loaderOf(Class<?> type) {
        return type.getClassLoader().getClass().getSimpleName();
    }

    public record RuntimeInfo(long pid, String contextId, String yourCode, String libraries) {
    }
}
