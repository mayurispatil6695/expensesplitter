package com.example.splitwise.controller;

import com.example.splitwise.model.Expense;
import com.example.splitwise.service.ExpenseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "http://localhost:3000") // ✅ Allow frontend access
@RestController
@RequestMapping("/api/groups")
public class ExpenseController {

    @Autowired
    private ExpenseService expenseService;

    // ✅ Create a new expense (equal or custom split)
    @PostMapping("/{groupId}/expenses")
    public Expense createExpense(
            @PathVariable Long groupId,
            @RequestBody Map<String, Object> body
    ) {
        String title = (String) body.get("title");
        Double totalAmount = Double.valueOf(body.get("totalAmount").toString());
        String currency = (String) body.getOrDefault("currency", "USD");
        String splitType = (String) body.getOrDefault("splitType", "EQUAL");
        Long paidBy = Long.valueOf(body.get("paidBy").toString());

        List<Map<String, Object>> shares = (List<Map<String, Object>>) body.get("shares");

        return expenseService.createExpense(groupId, paidBy, title, totalAmount, currency, splitType, shares);
    }

    // ✅ Get all expenses for a group
    @GetMapping("/{groupId}/expenses")
    public List<Expense> getExpenses(@PathVariable Long groupId) {
        return expenseService.getByGroup(groupId);
    }
}
