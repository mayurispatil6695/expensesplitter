package com.example.splitwise.controller;

import com.example.splitwise.dto.CreateSettlementDto;
import com.example.splitwise.model.Settlement;
import com.example.splitwise.service.SettlementService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/settlements")
@CrossOrigin(origins = "http://localhost:3000")
public class SettlementController {

    private final SettlementService service;

    public SettlementController(SettlementService service) {
        this.service = service;
    }

    // Create a settlement record
    @PostMapping
    public ResponseEntity<?> create(@RequestBody CreateSettlementDto dto) {

        if (dto.fromUser().equals(dto.toUser())) {
            return ResponseEntity.badRequest().body("Sender and receiver cannot be the same");
        }

        Settlement s = new Settlement();
        s.setFromUser(dto.fromUser());
        s.setToUser(dto.toUser());
        s.setAmount(dto.amount());
        s.setCurrency(dto.currency());
        s.setMethod(dto.method());
        s.setNote(dto.note());
        s.setGroupId(dto.groupId());           // IMPORTANT: store groupId as well

        Settlement saved = service.create(s);
        return ResponseEntity.ok(saved);
    }

    // Get settlements for a group
    @GetMapping("/group/{groupId}")
    public ResponseEntity<?> byGroup(@PathVariable Long groupId) {
        List<Settlement> list = service.byGroup(groupId);
        return ResponseEntity.ok(list);
    }

    // (Optional) get settlements for a user
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> byUser(@PathVariable Long userId) {
        return ResponseEntity.ok(service.byUser(userId));
    }
}
