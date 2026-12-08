package com.example.library_management_system.dto;

import java.math.BigDecimal;

public record FineResponse(
        Long id,
        Long borrowRecordId,
        Long memberId,
        String memberName,
        BigDecimal amount,
        boolean paid) {
}