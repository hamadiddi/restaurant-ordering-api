package com.hamadiddi.restaurant.auth.dto;

import com.hamadiddi.restaurant.auth.entity.Role;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AuthResponse {
    private String token;
    private String tokenType;
    private Long expiresIn;
    private String username;
    private Role role;
}
