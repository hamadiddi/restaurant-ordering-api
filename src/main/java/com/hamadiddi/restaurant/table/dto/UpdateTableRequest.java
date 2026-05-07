package com.hamadiddi.restaurant.table.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateTableRequest {
    @NotBlank(message = "is required")
    private String tableNumber;
}
