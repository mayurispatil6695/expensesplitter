package com.example.splitwise.repository;

import com.example.splitwise.model.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    // Find all expenses that belong to a specific group
    List<Expense> findByGroupId(Long groupId);

    // Find all expenses created by a specific user
    List<Expense> findByCreatedBy(Long userId);
}
