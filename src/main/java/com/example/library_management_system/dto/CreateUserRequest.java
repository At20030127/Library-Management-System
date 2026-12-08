package com.example.library_management_system.dto;

import com.example.library_management_system.entity.Role;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
        @NotBlank(message = "Username is required")
        @Pattern(regexp = "^[a-zA-Z0-9_.]{3,30}$",
                message = "Username must be 3-30 letters, digits, dots or underscores") String username,
        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 72, message = "Password must be 8-72 characters") String password,
        @NotNull(message = "Role is required") Role role) {
}