package com.example.splitwise.service;

import com.example.splitwise.model.Settlement;
import com.example.splitwise.repository.SettlementRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SettlementService {

    private final SettlementRepository repo;

    public SettlementService(SettlementRepository repo) {
        this.repo = repo;
    }

    // Create settlement
    public Settlement create(Settlement s) {
        return repo.save(s);
    }

    // Get settlements where user is involved
    public List<Settlement> byUser(Long userId) {
        return repo.findByFromUserOrToUser(userId, userId);
    }

    // Get all settlements inside a specific group
    public List<Settlement> byGroup(Long groupId) {
        return repo.findByGroupId(groupId);
    }
}
