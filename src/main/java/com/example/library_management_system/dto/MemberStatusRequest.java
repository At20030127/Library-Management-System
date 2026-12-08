package com.example.library_management_system.dto;

import com.example.library_management_system.entity.MemberStatus;

import jakarta.validation.constraints.NotNull;

public record MemberStatusRequest(
        @NotNull(message = "Status is required") MemberStatus status) {
}