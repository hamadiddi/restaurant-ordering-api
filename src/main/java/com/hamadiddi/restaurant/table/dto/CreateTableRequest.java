package com.hamadiddi.restaurant.table.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateTableRequest {
    @NotBlank(message = "is required")
    private String tableNumber;
}
