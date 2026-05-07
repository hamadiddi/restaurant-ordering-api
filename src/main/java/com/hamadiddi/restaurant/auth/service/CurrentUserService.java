package com.hamadiddi.restaurant.auth.service;

import com.hamadiddi.restaurant.auth.entity.User;
import com.hamadiddi.restaurant.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CurrentUserService {

    private final UserRepository userRepository;

    public Optional<User> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            return Optional.empty();
        }

        Object principal = authentication.getPrincipal();

        if (principal instanceof User user) {
            return Optional.of(user);
        }

        if (principal instanceof String username && !"anonymousUser".equals(username)) {
            return userRepository.findByUsername(username);
        }

        return Optional.empty();
    }

    public String getCurrentUsernameOrDefault(String fallback) {
        return getCurrentUser()
                .map(User::getUsername)
                .orElse(fallback);
    }
}
