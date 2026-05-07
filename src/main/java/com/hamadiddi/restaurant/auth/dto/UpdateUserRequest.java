package com.hamadiddi.restaurant.auth.dto;

import com.hamadiddi.restaurant.auth.entity.Role;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateUserRequest {
    @NotNull(message = "is required")
    private Role role;

    @NotNull(message = "is required")
    private Boolean enabled;
}
