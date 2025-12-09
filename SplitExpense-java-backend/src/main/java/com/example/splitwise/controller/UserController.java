package com.example.splitwise.controller;

import com.example.splitwise.model.User;
import com.example.splitwise.repository.UserRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@CrossOrigin(origins = "http://localhost:3000") // ✅ Allow frontend requests
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepo;

    public UserController(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

    // Return minimal safe info (no password hash!)
    @GetMapping
    public List<UserSummary> getAll() {
        return userRepo.findAll()
                .stream()
                .map(u -> new UserSummary(u.getId(), u.getName(), u.getEmail()))
                .toList();
    }

    public record UserSummary(Long id, String name, String email) {}
}
