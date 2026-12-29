package com.example.swaggerdemo.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

@Schema(description = "The data needed to create a product")
public record CreateProductRequest(
        @Schema(description = "Name of the product", example = "Smartphone")
        @NotBlank @Size(max = 80) String name,

        @Schema(description = "Price in US dollars", example = "499.99")
        @NotNull @DecimalMin("0.01") BigDecimal price) {
}
