package com.example.splitwise.service;

import com.example.splitwise.model.*;
import com.example.splitwise.repository.*;
import com.example.splitwise.service.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepo;
    private final GroupRepository groupRepo;
    private final UserRepository userRepo;
    private final ExpenseShareRepository shareRepo;
    private final NotificationService notificationService;
    private final WhatsAppService whatsappService;
   

    public ExpenseService(ExpenseRepository expenseRepo,
                          GroupRepository groupRepo,
                          UserRepository userRepo,
                          ExpenseShareRepository shareRepo,
                          NotificationService notificationService,
                          WhatsAppService whatsappService
                          ) {

        this.expenseRepo = expenseRepo;
        this.groupRepo = groupRepo;
        this.userRepo = userRepo;
        this.shareRepo = shareRepo;
        this.notificationService = notificationService;
        this.whatsappService= whatsappService;
       
    }


    @Transactional
    public Expense createExpense(Long groupId, Long paidBy, String title, Double totalAmount,
                                 String currency, String splitType, List<Map<String, Object>> shares) {

        Group group = groupRepo.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found"));
        User payer = userRepo.findById(paidBy)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Expense expense = new Expense();
        expense.setGroupId(groupId);
        expense.setCreatedBy(paidBy);
        expense.setTitle(title);
        expense.setCurrency(currency);
        expense.setTotalAmount(totalAmount);
        expense.setPaidAt(Instant.now());
        expenseRepo.save(expense);

        List<ExpenseShare> shareList = new ArrayList<>();

        // Equal split
        if ("EQUAL".equalsIgnoreCase(splitType)) {
            Set<Long> memberIds = group.getMembers();
            if (memberIds == null || memberIds.isEmpty()) {
                throw new RuntimeException("Group has no members");
            }

            double eachShare = totalAmount / memberIds.size();

            for (Long memberId : memberIds) {
                User member = userRepo.findById(memberId)
                        .orElseThrow(() -> new RuntimeException("User not found: " + memberId));

                ExpenseShare share = new ExpenseShare();
                share.setExpense(expense);
                share.setUser(member);
                share.setShareAmount(eachShare);
                share.setPaid(memberId.equals(paidBy));

                shareList.add(share);
            }
        }

        // Custom split
        else if ("CUSTOM".equalsIgnoreCase(splitType) && shares != null) {
            for (Map<String, Object> entry : shares) {
                Long uid = Long.valueOf(entry.get("userId").toString());
                Double amount = Double.valueOf(entry.get("amount").toString());

                User user = userRepo.findById(uid)
                        .orElseThrow(() -> new RuntimeException("User not found: " + uid));

                ExpenseShare share = new ExpenseShare();
                share.setExpense(expense);
                share.setUser(user);
                share.setShareAmount(amount);
                share.setPaid(uid.equals(paidBy));

                shareList.add(share);
            }
        }

        shareRepo.saveAll(shareList);
        expense.setShares(shareList);

        // =============================
        // EMAIL NOTIFICATIONS
        // =============================

        for (ExpenseShare share : shareList) {

            Long userId = share.getUser().getId();
            User targetUser = share.getUser();  // ← This is the right user object
            String email = targetUser.getEmail();

            // Skip payer
            if (userId.equals(paidBy)) continue;

            double amount = share.getShareAmount();
            String payerName = payer.getName();
            String phone = targetUser.getPhoneNumber();

            // Email 1 — expense added
            notificationService.sendExpenseAddedEmail(
                    email,
                    payerName,
                    title,
                    amount
            );

            // WhatsApp
            whatsappService.sendWhatsApp(
                    phone,
                    "💸 New Expense: " + title +
                    "\nYou owe ₹" + amount
            );

           

            // Email 2 — settlement reminder
            notificationService.sendSettlementReminder(
                    email,
                    payerName,
                    amount
            );
        }


            

        return expenseRepo.save(expense);
    }

    
    public List<Expense> getByGroup(Long groupId) {
        return expenseRepo.findByGroupId(groupId);
    }
}
