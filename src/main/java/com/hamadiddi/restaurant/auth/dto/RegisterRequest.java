package com.hamadiddi.restaurant.auth.dto;

import com.hamadiddi.restaurant.auth.entity.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequest {
    @NotBlank(message = "is required")
    private String username;

    @NotBlank(message = "is required")
    @Size(min = 6, message = "must have at least 6 characters")
    private String password;

    @NotNull(message = "is required")
    private Role role;
}
