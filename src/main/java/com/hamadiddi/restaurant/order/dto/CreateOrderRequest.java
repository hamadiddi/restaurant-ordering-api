package com.hamadiddi.restaurant.order.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CreateOrderRequest {
    private String qrCode;

    private String tableNumber;

    private String customerNote;

    @Valid
    @NotEmpty(message = "must have at least one item")
    private List<OrderItemRequest> items;
}
