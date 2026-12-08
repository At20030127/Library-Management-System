package com.example.library_management_system.dto;

import java.time.LocalDateTime;

import com.example.library_management_system.entity.ReservationStatus;

public record ReservationResponse(
        Long id,
        Long memberId,
        String memberName,
        Long bookId,
        String bookTitle,
        LocalDateTime reservedAt,
        LocalDateTime notifiedAt,
        ReservationStatus status) {
}