package com.example.library_management_system.dto;

import jakarta.validation.constraints.NotNull;

public record ReserveBookRequest(
        @NotNull(message = "Book is required") Long bookId) {
}