package com.example.library_management_system.dto;

import jakarta.validation.constraints.NotNull;

public record ReservationRequest(
        @NotNull(message = "Member is required") Long memberId,
        @NotNull(message = "Book is required") Long bookId) {
}