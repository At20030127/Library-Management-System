package com.example.library_management_system.dto;

import java.time.LocalDate;

import com.example.library_management_system.entity.MemberStatus;

public record MemberResponse(
        Long id,
        String name,
        String email,
        String phone,
        LocalDate membershipDate,
        MemberStatus status) {
}