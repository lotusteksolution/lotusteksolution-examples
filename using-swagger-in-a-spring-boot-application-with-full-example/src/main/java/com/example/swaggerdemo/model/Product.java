package com.example.swaggerdemo.model;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(description = "A product that is for sale")
public record Product(
        @Schema(description = "Unique identifier", example = "1") Long id,
        @Schema(description = "Name of the product", example = "Laptop") String name,
        @Schema(description = "Price in US dollars", example = "999.99") BigDecimal price) {
}
