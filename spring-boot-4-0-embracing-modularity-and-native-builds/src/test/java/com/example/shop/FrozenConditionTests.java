package com.example.shop;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.aot.test.generate.TestGenerationContext;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.aot.ApplicationContextAotGenerator;
import org.springframework.context.support.GenericApplicationContext;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.test.tools.TestCompiler;

public class FrozenConditionTests {

    @Test
    void turningThePropertyOnAfterTheBuildDoesNothing() {
        // "Build": AOT processing runs while the property is not set
        var generation = new TestGenerationContext();
        try (var buildContext = new AnnotationConfigApplicationContext()) {
            buildContext.register(GiftWrapConfig.class);
            new ApplicationContextAotGenerator().processAheadOfTime(buildContext, generation);
        }
        generation.writeGeneratedContent();

        // "Run": start from the generated code with the property switched on
        TestCompiler.forSystem().with(generation).compile(compiled -> {
            var initializer = compiled.getInstance(ApplicationContextInitializer.class);
            try (var runContext = new GenericApplicationContext()) {
                switchOn(runContext);
                initializer.initialize(runContext);
                runContext.refresh();
                assertThat(runContext.containsBean("giftWrapper")).isFalse();
            }
        });
    }

    @Test
    void theSamePropertyWorksWithoutAot() {
        try (var context = new AnnotationConfigApplicationContext()) {
            switchOn(context);
            context.register(GiftWrapConfig.class);
            context.refresh();
            assertThat(context.containsBean("giftWrapper")).isTrue();
        }
    }

    private static void switchOn(GenericApplicationContext context) {
        context.getEnvironment().getPropertySources()
                .addFirst(new MapPropertySource("runtime", Map.of("shop.gift-wrap", "true")));
    }

    @Configuration(proxyBeanMethods = false)
    public static class GiftWrapConfig {

        @Bean
        @ConditionalOnProperty("shop.gift-wrap")
        public String giftWrapper() {
            return "gift wrapper";
        }
    }
}
