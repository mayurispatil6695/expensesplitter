package com.example.splitwise.dto;

import java.util.List;

public record CreateGroupDto(
        String name,
        String description,
        List<Long> members,
        Long userId        // ✅ NEW FIELD
) {}
