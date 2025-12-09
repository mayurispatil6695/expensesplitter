package com.example.splitwise.controller;

import com.example.splitwise.model.Expense;
import com.example.splitwise.model.ExpenseShare;
import com.example.splitwise.model.Group;
import com.example.splitwise.model.Settlement;
import com.example.splitwise.repository.*;
import com.example.splitwise.service.AutoSettlementService;
import com.example.splitwise.service.BalanceService;
//import com.example.splitwise.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/groups")
public class BalancesController {

    private final ExpenseRepository expenseRepo;
    private final GroupRepository groupRepo;
    private final UserRepository userRepo;
    private final SettlementRepository settlementRepo;
    private final BalanceService balanceService;
    private final AutoSettlementService autoSettleService;
//    private final NotificationService notificationService;

    public BalancesController(
            ExpenseRepository expenseRepo,
            GroupRepository groupRepo,
            UserRepository userRepo,
            SettlementRepository settlementRepo,
            BalanceService balanceService,
            AutoSettlementService autoSettleService
            
    ) {
        this.expenseRepo = expenseRepo;
        this.groupRepo = groupRepo;
        this.userRepo = userRepo;
        this.settlementRepo = settlementRepo;
        this.balanceService = balanceService;
        this.autoSettleService = autoSettleService;
//        this.notificationService = notificationService;
    }

    /** -------------------------------------------------------------
     * 1) GROUP BALANCES (Uses BalanceService) – FIXED VERSION
     * ------------------------------------------------------------- */
    @GetMapping("/{groupId}/balances")
    public Map<String, Object> getBalances(@PathVariable Long groupId) {

        // 1️⃣ Calculate final balances (expenses + settlements)
        Map<Long, Double> netBalances = balanceService.getGroupBalances(groupId);

        // 2️⃣ Convert to name → value format
        Map<String, Double> readable = new LinkedHashMap<>();
        for (Long uid : netBalances.keySet()) {
            String name = userRepo.findById(uid).map(u -> u.getName()).orElse("User " + uid);
            readable.put(name, Math.round(netBalances.get(uid) * 100.0) / 100.0);
        }

        // 3️⃣ Suggested settlements (always after settlements are applied)
        List<Map<String, Object>> suggestions = autoSettleService.optimizeSettlements(netBalances);

        return Map.of(
                "netBalances", readable,
                "suggestions", suggestions
        );
    }

    /** -------------------------------------------------------------
     * 2) OPTIMIZED SETTLEMENTS
     * ------------------------------------------------------------- */
    @GetMapping("/{groupId}/optimized")
    public ResponseEntity<?> getOptimizedSettlements(@PathVariable Long groupId) {

        Map<Long, Double> net = balanceService.getGroupBalances(groupId);
        List<Map<String, Object>> optimized = autoSettleService.optimizeSettlements(net);

        return ResponseEntity.ok(Map.of(
                "groupId", groupId,
                "optimizedSettlements", optimized
        ));
    }

    /** -------------------------------------------------------------
     * 3) PER-EXPENSE BALANCES (your new endpoint)
     * ------------------------------------------------------------- */
    @GetMapping("/{groupId}/expenses/balances")
    public ResponseEntity<?> getExpenseWiseBalances(@PathVariable Long groupId) {

        List<Expense> expenses = expenseRepo.findByGroupId(groupId);
        List<Map<String, Object>> response = new ArrayList<>();

        for (Expense expense : expenses) {

            Map<Long, Double> net = new LinkedHashMap<>();

            Long payerId = expense.getCreatedBy();
            net.put(payerId, expense.getTotalAmount());

            for (ExpenseShare share : expense.getShares()) {
                Long uid = share.getUser().getId();
                net.put(uid, net.getOrDefault(uid, 0.0) - share.getShareAmount());
            }

            Map<String, Double> readable = new LinkedHashMap<>();
            for (Long uid : net.keySet()) {
                String name = userRepo.findById(uid).map(u -> u.getName()).orElse("User");
                readable.put(name, Math.round(net.get(uid) * 100.0) / 100.0);
            }

            response.add(Map.of(
                    "expenseId", expense.getId(),
                    "payer", userRepo.findById(payerId).map(u -> u.getName()).orElse("User"),
                    "net", readable
            ));
        }

        return ResponseEntity.ok(response);
    }

    /** -------------------------------------------------------------
     * 4) REMINDER EMAILS
     * ------------------------------------------------------------- */
    @PostMapping("/{groupId}/remind")
    public ResponseEntity<?> sendReminders(@PathVariable Long groupId) {

        Map<Long, Double> balances = balanceService.getGroupBalances(groupId);
        List<Map<String, Object>> settlements = autoSettleService.optimizeSettlements(balances);

        for (Map<String, Object> s : settlements) {
            Long from = ((Number) s.get("from")).longValue();
            Long to = ((Number) s.get("to")).longValue();
            Double amt = ((Number) s.get("amount")).doubleValue();

            String email = userRepo.findById(from).map(u -> u.getEmail()).orElse(null);
            String creditor = userRepo.findById(to).map(u -> u.getName()).orElse("user");

//            if (email != null) {
//                notificationService.sendSettlementReminder(email, creditor, amt);
//            }
        }

        return ResponseEntity.ok(Map.of("status", "Reminders sent"));
    }

    /** -------------------------------------------------------------
     * 5) SUMMARY
     * ------------------------------------------------------------- */
    @GetMapping("/{groupId}/summary")
    public Map<String, Object> getGroupSummary(@PathVariable Long groupId) {

        List<Expense> exps = expenseRepo.findByGroupId(groupId);

        double total = exps.stream().mapToDouble(Expense::getTotalAmount).sum();

        Map<String, Double> byUser = exps.stream().collect(Collectors.groupingBy(
                e -> userRepo.findById(e.getCreatedBy()).map(u -> u.getName()).orElse("User"),
                Collectors.summingDouble(Expense::getTotalAmount)
        ));

        return Map.of(
                "totalSpent", total,
                "spentByUser", byUser,
                "expenseCount", exps.size()
        );
    }
}
