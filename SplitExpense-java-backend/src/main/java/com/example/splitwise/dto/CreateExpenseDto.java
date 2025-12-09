package com.example.splitwise.dto;
import java.util.List;
import java.util.Map;

public record CreateExpenseDto(
    String title,
    Double totalAmount,
    String currency,
    String splitType, // "EQUAL" or "CUSTOM"
    List<Map<String, Object>> shares // when CUSTOM: list of {"userId":..., "amount":...}
) {}
