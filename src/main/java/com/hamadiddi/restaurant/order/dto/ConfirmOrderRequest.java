package com.hamadiddi.restaurant.order.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ConfirmOrderRequest {
    @NotBlank(message = "is required")
    private String waiterName;

    private String note;
}
