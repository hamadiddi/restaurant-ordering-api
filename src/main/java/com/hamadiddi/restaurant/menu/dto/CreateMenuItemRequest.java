package com.hamadiddi.restaurant.menu.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class CreateMenuItemRequest {
    @NotNull(message = "is required")
    @Positive(message = "must be greater than zero")
    private Long categoryId;

    @NotBlank(message = "is required")
    private String name;

    private String description;

    @NotNull(message = "is required")
    @Positive(message = "must be greater than zero")
    private BigDecimal price;

    private String imageUrl;
}
