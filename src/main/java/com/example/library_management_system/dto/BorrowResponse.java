package com.example.library_management_system.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.example.library_management_system.entity.BorrowStatus;

public record BorrowResponse(
        Long id,
        Long memberId,
        String memberName,
        Long bookId,
        String bookTitle,
        LocalDate issueDate,
        LocalDate dueDate,
        LocalDate returnDate,
        BorrowStatus status,
        BigDecimal fineAmount) {
}