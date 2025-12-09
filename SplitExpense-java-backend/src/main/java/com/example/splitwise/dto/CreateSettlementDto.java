package com.example.splitwise.dto;

public record CreateSettlementDto(
        Long fromUser,
        Long toUser,
        Double amount,
        String currency,
        String method,
        String note,
        Long groupId
) {}
