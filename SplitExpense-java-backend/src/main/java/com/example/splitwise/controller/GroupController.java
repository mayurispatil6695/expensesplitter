package com.example.splitwise.controller;

import com.example.splitwise.dto.AddMemberDto;
import com.example.splitwise.dto.CreateGroupDto;
import com.example.splitwise.model.Group;
import com.example.splitwise.model.User;
import com.example.splitwise.repository.UserRepository;
import com.example.splitwise.service.GroupService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/groups")
public class GroupController {

    private final GroupService service;
    private final UserRepository userRepo;

    public GroupController(GroupService service, UserRepository userRepo) {
        this.service = service;
        this.userRepo = userRepo;
    }

    @PostMapping
    public ResponseEntity<?> createGroup(@RequestBody CreateGroupDto dto) {

        if (dto.userId() == null) {
            return ResponseEntity.badRequest().body("userId missing");
        }

        Group g = new Group();
        g.setName(dto.name());
        g.setDescription(dto.description());
        g.setCreatedBy(dto.userId());

        g.getMembers().add(dto.userId());

        if (dto.members() != null) {
            g.getMembers().addAll(dto.members());
        }

        Group saved = service.createGroup(g);
        return ResponseEntity.ok(saved);
    }

    @PostMapping("/{id}/members")
    public ResponseEntity<?> addMember(@PathVariable Long id, @RequestBody AddMemberDto dto) {
        Group g = service.findById(id).orElseThrow();
        g.getMembers().add(dto.userId());
        service.save(g);
        return ResponseEntity.ok(Map.of("message", "member added"));
    }

    @GetMapping
    public ResponseEntity<?> listGroups(@RequestParam Long userId) {
        var all = service.findByMember(userId);
        return ResponseEntity.ok(all);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getSingleGroup(@PathVariable Long id) {
        Group g = service.findById(id).orElseThrow();
        return ResponseEntity.ok(g);
    }

    // UPDATED: Return full user details
    @GetMapping("/{id}/members")
    public ResponseEntity<?> getGroupMembers(@PathVariable Long id) {
        Group g = service.findById(id).orElseThrow();

        List<User> users = g.getMembers().stream()
                .map(uid -> userRepo.findById(uid).orElse(null))
                .filter(u -> u != null)
                .toList();

        return ResponseEntity.ok(users);
    }
}
