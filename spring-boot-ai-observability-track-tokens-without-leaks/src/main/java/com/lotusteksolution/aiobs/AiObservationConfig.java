package com.lotusteksolution.aiobs;

import io.micrometer.common.KeyValue;
import io.micrometer.observation.ObservationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class AiObservationConfig {

    @Bean
    ObservationFilter aiFeatureTagFilter() {
        return context -> {
            String name = context.getName();
            if (name != null && (name.startsWith("spring.ai.") || name.startsWith("gen_ai."))) {
                context.addLowCardinalityKeyValue(KeyValue.of("app.feature", "sentiment"));
            }
            return context;
        };
    }
}
