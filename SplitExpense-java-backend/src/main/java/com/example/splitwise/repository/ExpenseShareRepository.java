package com.example.splitwise.repository;

import com.example.splitwise.model.ExpenseShare;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ExpenseShareRepository extends JpaRepository<ExpenseShare, Long> {
    List<ExpenseShare> findByExpense_Id(Long expenseId);
}
