package com.agrimarket.agrimarket.controller;


import com.agrimarket.agrimarket.Security.CustomUserPrincipal;
import com.agrimarket.agrimarket.dto.UserDTO;
import com.agrimarket.agrimarket.entity.User;
import com.agrimarket.agrimarket.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            Map<String, Object> response = authService.authenticateUser(
                    loginRequest.getEmail(),
                    loginRequest.getPassword()
            );
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignUpRequest signUpRequest) {
        try {
            Map<String, Object> additionalData = new HashMap<>();

            if (signUpRequest.getRole() == User.Role.FARMER) {
                additionalData.put("farmName", signUpRequest.getFarmName());
                additionalData.put("farmAddress", signUpRequest.getFarmAddress());
                additionalData.put("farmSize", signUpRequest.getFarmSize());
                additionalData.put("farmingExperience", signUpRequest.getFarmingExperience());
                additionalData.put("organicCertified", signUpRequest.getOrganicCertified());
            }

            UserDTO user = authService.registerUser(
                    signUpRequest.getFirstName(),
                    signUpRequest.getLastName(),
                    signUpRequest.getEmail(),
                    signUpRequest.getPassword(),
                    signUpRequest.getPhoneNumber(),
                    signUpRequest.getRole(),
                    additionalData
            );

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "User registered successfully");
            response.put("user", user);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(Authentication authentication) {
        try {
            CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal(); // Updated cast
            UserDTO user = authService.getCurrentUser();
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error fetching user details");
        }
    }

    @PutMapping("/me")
    public ResponseEntity<?> updateProfile(Authentication authentication,
                                           @RequestBody Map<String, Object> updates) {
        try {
            CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal(); // Updated cast
            UserDTO user = authService.updateProfile(userPrincipal.getId(), updates);
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(Authentication authentication,
                                            @RequestBody ChangePasswordRequest request) {
        try {
            CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal(); // Updated cast
            boolean success = authService.changePassword(
                    userPrincipal.getId(),
                    request.getCurrentPassword(),
                    request.getNewPassword()
            );

            if (success) {
                return ResponseEntity.ok(Map.of("message", "Password changed successfully"));
            } else {
                return ResponseEntity.badRequest().body(Map.of("message", "Current password is incorrect"));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // Request DTOs remain the same...
    public static class LoginRequest {
        private String email;
        private String password;

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    public static class SignUpRequest {
        private String firstName;
        private String lastName;
        private String email;
        private String password;
        private String phoneNumber;
        private User.Role role;

        // Farmer specific fields
        private String farmName;
        private String farmAddress;
        private java.math.BigDecimal farmSize;
        private Integer farmingExperience;
        private Boolean organicCertified;

        // Getters and setters remain the same...
        public String getFirstName() { return firstName; }
        public void setFirstName(String firstName) { this.firstName = firstName; }

        public String getLastName() { return lastName; }
        public void setLastName(String lastName) { this.lastName = lastName; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }

        public String getPhoneNumber() { return phoneNumber; }
        public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

        public User.Role getRole() { return role; }
        public void setRole(User.Role role) { this.role = role; }

        public String getFarmName() { return farmName; }
        public void setFarmName(String farmName) { this.farmName = farmName; }

        public String getFarmAddress() { return farmAddress; }
        public void setFarmAddress(String farmAddress) { this.farmAddress = farmAddress; }

        public java.math.BigDecimal getFarmSize() { return farmSize; }
        public void setFarmSize(java.math.BigDecimal farmSize) { this.farmSize = farmSize; }

        public Integer getFarmingExperience() { return farmingExperience; }
        public void setFarmingExperience(Integer farmingExperience) { this.farmingExperience = farmingExperience; }

        public Boolean getOrganicCertified() { return organicCertified; }
        public void setOrganicCertified(Boolean organicCertified) { this.organicCertified = organicCertified; }
    }

    public static class ChangePasswordRequest {
        private String currentPassword;
        private String newPassword;

        public String getCurrentPassword() { return currentPassword; }
        public void setCurrentPassword(String currentPassword) { this.currentPassword = currentPassword; }

        public String getNewPassword() { return newPassword; }
        public void setNewPassword(String newPassword) { this.newPassword = newPassword; }
    }
}
