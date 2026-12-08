package com.example.library_management_system.dto;

import com.example.library_management_system.entity.Role;

public record UserResponse(Long id, String username, Role role, Long memberId) {
}