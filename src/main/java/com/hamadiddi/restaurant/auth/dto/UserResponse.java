package com.hamadiddi.restaurant.auth.dto;

import com.hamadiddi.restaurant.auth.entity.Role;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class UserResponse {
    private Long id;
    private String username;
    private Role role;
    private Boolean enabled;
    private LocalDateTime createdAt;
}
