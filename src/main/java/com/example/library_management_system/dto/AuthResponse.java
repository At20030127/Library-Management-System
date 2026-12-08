package com.example.library_management_system.dto;

import com.example.library_management_system.entity.Role;

public record AuthResponse(
        String token,
        String tokenType,
        String username,
        Role role,
        Long memberId) {
}