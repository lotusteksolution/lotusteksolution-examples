package com.example.types;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

class InjectionTypesTest {

    @Test
    void springFillsAllThree() {
        new ApplicationContextRunner()
                .withBean(GreetingService.class)
                .withBean(ConstructorGreeter.class)
                .withBean(SetterGreeter.class)
                .withBean(FieldGreeter.class)
                .run(context -> {
                    assertThat(context.getBean(ConstructorGreeter.class).greet("John")).isEqualTo("Hello, John!");
                    assertThat(context.getBean(SetterGreeter.class).greet("John")).isEqualTo("Hello, John!");
                    assertThat(context.getBean(FieldGreeter.class).greet("John")).isEqualTo("Hello, John!");
                });
    }

    @Test
    void onlyTheConstructorRefusesAHalfBuiltObject() {
        assertThatNullPointerException().isThrownBy(() -> new FieldGreeter().greet("John"));
        assertThatNullPointerException().isThrownBy(() -> new SetterGreeter().greet("John"));
        // new ConstructorGreeter() does not compile: the service is required.
        assertThat(new ConstructorGreeter(new GreetingService()).greet("John")).isEqualTo("Hello, John!");
    }
}
