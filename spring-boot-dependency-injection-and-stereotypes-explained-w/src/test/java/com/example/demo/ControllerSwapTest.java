package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Import;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Controller;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
@Import({ControllerSwapTest.ComponentEndpoint.class, ControllerSwapTest.PlainControllerEndpoint.class,
        ControllerSwapTest.PathInTheWrongPlace.class})
class ControllerSwapTest {

    record Status(String state) {
    }

    @Component
    @ResponseBody
    @RequestMapping("/swap/component")
    static class ComponentEndpoint {
        @GetMapping
        Status status() {
            return new Status("up");
        }
    }

    @Controller
    static class PlainControllerEndpoint {
        @GetMapping({"/swap/controller", "/swapped"})
        Status status() {
            return new Status("up");
        }
    }

    @RestController("/swap/name") // this is a bean name, not a path
    static class PathInTheWrongPlace {
        @GetMapping("/status")
        Status status() {
            return new Status("up");
        }
    }

    @Autowired
    RestTestClient client;

    @Test
    void componentIsABeanButItsUrlDoesNotExist(@Autowired ApplicationContext context) {
        assertThat(context.getBeansOfType(ComponentEndpoint.class)).hasSize(1);

        client.get().uri("/swap/component").exchange().expectStatus().isNotFound();
    }

    @Test
    void plainControllerLooksForAViewInsteadOfReturningJson() {
        client.get().uri("/swap/controller").exchange().expectStatus().isNotFound();
        client.get().uri("/swapped").exchange().expectStatus().isEqualTo(500); // Circular view path
    }

    @Test
    void valueOfRestControllerIsNotAPath(@Autowired ApplicationContext context) {
        assertThat(context.containsBean("/swap/name")).isTrue();

        client.get().uri("/swap/name/status").exchange().expectStatus().isNotFound();
        client.get().uri("/status").exchange().expectStatus().isOk();
    }
}
