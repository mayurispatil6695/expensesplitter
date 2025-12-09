package com.example.splitwise.controller;

import com.example.splitwise.model.Expense;
import com.example.splitwise.repository.ExpenseRepository;
import org.springframework.web.bind.annotation.*;

import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

@CrossOrigin(origins = "http://localhost:3000") // ✅ Allow frontend access
@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final ExpenseRepository expenseRepo;

    public AnalyticsController(ExpenseRepository expenseRepo) {
        this.expenseRepo = expenseRepo;
    }

    @GetMapping("/user/{userId}/monthly")
    public Map<String, Object> getUserMonthlyStats(@PathVariable Long userId) {
        List<Expense> all = expenseRepo.findAll();
        Map<Month, Double> monthly = new EnumMap<>(Month.class);

        for (Expense e : all) {
            if (e.getCreatedBy().equals(userId)) {
                Month m = e.getPaidAt().atZone(ZoneId.systemDefault()).getMonth();
                monthly.put(m, monthly.getOrDefault(m, 0.0) + e.getTotalAmount());
            }
        }

        double total = monthly.values().stream().mapToDouble(Double::doubleValue).sum();
        return Map.of(
                "userId", userId,
                "total", total,
                "monthlyBreakdown", monthly
        );
    }

    @GetMapping("/group/{groupId}/summary")
    public Map<String, Object> getGroupSummary(@PathVariable Long groupId) {
        List<Expense> exps = expenseRepo.findByGroupId(groupId);
        double totalSpent = exps.stream().mapToDouble(Expense::getTotalAmount).sum();

        Map<Long, Double> byUser = exps.stream()
                .collect(Collectors.groupingBy(
                        Expense::getCreatedBy,
                        Collectors.summingDouble(Expense::getTotalAmount)
                ));

        return Map.of(
                "groupId", groupId,
                "totalSpent", totalSpent,
                "byUser", byUser
        );
    }
}
