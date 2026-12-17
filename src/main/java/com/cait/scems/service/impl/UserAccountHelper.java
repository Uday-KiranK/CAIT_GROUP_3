package com.cait.scems.service.impl;

import com.cait.scems.entity.Role;
import com.cait.scems.entity.User;
import com.cait.scems.exception.DuplicateResourceException;
import com.cait.scems.exception.ResourceNotFoundException;
import com.cait.scems.exception.UnauthorizedActionException;
import com.cait.scems.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Shared helper for user account creation, uniqueness checks, and authenticated user lookup.
 */
@Component
public class UserAccountHelper {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserAccountHelper(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User createUserAccount(String username, String email, String rawPassword, String fullName, Role role) {
        String normalizedUsername = username.trim();
        String normalizedEmail = email.trim().toLowerCase();

        if (userRepository.existsByUsername(normalizedUsername)) {
            throw new DuplicateResourceException("Username '" + normalizedUsername + "' is already taken");
        }
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateResourceException("Email '" + normalizedEmail + "' is already registered");
        }

        User user = new User(
                normalizedUsername,
                normalizedEmail,
                passwordEncoder.encode(rawPassword),
                fullName.trim(),
                role
        );
        return userRepository.save(user);
    }

    public void updateUserProfile(User user, String newEmail, String newFullName) {
        String normalizedEmail = newEmail.trim().toLowerCase();
        if (!user.getEmail().equalsIgnoreCase(normalizedEmail) && userRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateResourceException("Email '" + normalizedEmail + "' is already registered");
        }
        user.setEmail(normalizedEmail);
        user.setFullName(newFullName.trim());
    }

    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new UnauthorizedActionException("Authentication is required to access this resource");
        }
        return userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found"));
    }

    public boolean isAdmin(User user) {
        return user.getRole() == Role.ROLE_ADMIN;
    }
}
