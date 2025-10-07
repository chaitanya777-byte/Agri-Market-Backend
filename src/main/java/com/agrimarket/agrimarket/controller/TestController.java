package com.agrimarket.agrimarket.controller;

import com.agrimarket.agrimarket.entity.User;
import com.agrimarket.agrimarket.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/test")
public class TestController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/users/{email}")
    public ResponseEntity<Map<String, Object>> testUserLookup(@PathVariable String email) {
        Map<String, Object> response = new HashMap<>();

        Optional<User> userOptional = userRepository.findByEmail(email);
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            response.put("found", true);
            response.put("email", user.getEmail());
            response.put("role", user.getRole());
            response.put("isActive", user.getIsActive());
            response.put("passwordLength", user.getPassword().length());
        } else {
            response.put("found", false);
        }

        return ResponseEntity.ok(response);
    }

    @PostMapping("/password-check")
    public ResponseEntity<Map<String, Object>> testPasswordCheck(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        String password = request.get("password");

        Map<String, Object> response = new HashMap<>();

        Optional<User> userOptional = userRepository.findByEmail(email);
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            boolean matches = passwordEncoder.matches(password, user.getPassword());
            response.put("passwordMatches", matches);
            response.put("encodedPassword", user.getPassword().substring(0, 10) + "...");
        } else {
            response.put("userFound", false);
        }

        return ResponseEntity.ok(response);
    }
}
