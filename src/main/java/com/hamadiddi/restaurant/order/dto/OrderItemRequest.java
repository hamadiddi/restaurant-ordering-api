package com.hamadiddi.restaurant.order.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderItemRequest {
    @NotNull(message = "is required")
    @Positive(message = "must be greater than zero")
    private Long menuItemId;

    @NotNull(message = "is required")
    @Positive(message = "must be greater than zero")
    private Integer quantity;

    private String note;
}
