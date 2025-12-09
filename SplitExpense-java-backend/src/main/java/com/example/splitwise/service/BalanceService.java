package com.example.splitwise.service;

import com.example.splitwise.model.Expense;
import com.example.splitwise.model.ExpenseShare;
import com.example.splitwise.model.Settlement;
import com.example.splitwise.repository.ExpenseRepository;
import com.example.splitwise.repository.SettlementRepository;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class BalanceService {

    private final ExpenseRepository expenseRepo;
    private final SettlementRepository settlementRepo;

    public BalanceService(ExpenseRepository expenseRepo, SettlementRepository settlementRepo) {
        this.expenseRepo = expenseRepo;
        this.settlementRepo = settlementRepo;
    }

    /**
     * Calculate net balances inside a group.
     * +ve → user should receive money
     * -ve → user owes money
     */
    public Map<Long, Double> getGroupBalances(Long groupId) {

        Map<Long, Double> net = new HashMap<>();

        // 1️⃣ Fetch all expenses in the group
        List<Expense> expenses = expenseRepo.findByGroupId(groupId);

        for (Expense exp : expenses) {

            Long payerId = exp.getCreatedBy();
            double totalAmount = exp.getTotalAmount();

            net.put(payerId, net.getOrDefault(payerId, 0.0) + totalAmount);

            // Subtract shares from users
            for (ExpenseShare share : exp.getShares()) {
                Long u = share.getUser().getId();
                double s = share.getShareAmount();

                net.put(u, net.getOrDefault(u, 0.0) - s);
            }
        }

        // 2️⃣ Apply settlements
        List<Settlement> settlements = settlementRepo.findByGroupId(groupId);

        for (Settlement s : settlements) {
            Long from = s.getFromUser();
            Long to = s.getToUser();
            double amount = s.getAmount();

            // fromUser paid → reduce debt
            net.put(from, net.getOrDefault(from, 0.0) + amount);

            // toUser received → reduce credit
            net.put(to, net.getOrDefault(to, 0.0) - amount);
        }

        return net;
    }
}
