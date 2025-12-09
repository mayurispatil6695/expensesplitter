package com.example.splitwise.controller;

import com.example.splitwise.model.User;
import com.example.splitwise.repository.UserRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;

import java.util.Map;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    UserRepository userRepo;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> body) {

        System.out.println("📩 Register request: " + body);

        try {
            String email = body.get("email");
            String name = body.get("name");
            String password = body.get("password");
            String phone = body.get("phoneNumber");   // ← ADD THIS

            if (email == null || password == null || name == null || phone == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Missing fields"));
            }

            if (userRepo.findByEmail(email).isPresent()) {
                return ResponseEntity.status(409).body(Map.of("error", "Email already exists"));
            }

            User user = new User();
            user.setEmail(email);
            user.setName(name);
            user.setPasswordHash(password);
            user.setPhoneNumber(phone);   // ← SAVE PHONE NUMBER

            userRepo.save(user);
            return ResponseEntity.ok(
                    Map.of(
                            "id", user.getId(),
                            "name", user.getName(),
                            "email", user.getEmail(),
                            "phoneNumber", user.getPhoneNumber()
                    )
            );


        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(Map.of("error", e.getMessage()));
        }
    }


    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        try {
            String email = body.get("email");
            String password = body.get("password");

            User user = userRepo.findByEmail(email).orElse(null);
            if (user == null || !user.getPasswordHash().equals(password)) {
                return ResponseEntity.status(401).body(Map.of("error", "Invalid credentials"));
            }

            return ResponseEntity.ok(Map.of(
                    "message", "Login successful",
                    "user", Map.of(
                            "id", user.getId(),
                            "name", user.getName(),
                            "email", user.getEmail()
                    )
            ));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(Map.of("error", e.getMessage()));
        }
    }
}
