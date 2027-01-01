package com.example.cloudconfig;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("myapp")
public record MyAppProperties(@NotNull @Valid Feature feature, @NotNull @Valid Checkout checkout) {

    // Boolean, not boolean: a missing value must be null so that @NotNull can catch it
    public record Feature(@NotNull Boolean newCheckout) {
    }

    public record Checkout(@NotNull Integer maxItems) {
    }
}
