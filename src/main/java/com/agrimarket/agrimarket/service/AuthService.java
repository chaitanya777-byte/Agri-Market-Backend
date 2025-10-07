package com.agrimarket.agrimarket.service;

import com.agrimarket.agrimarket.Security.CustomUserPrincipal;
import com.agrimarket.agrimarket.Security.JwtTokenProvider;
import com.agrimarket.agrimarket.dto.UserDTO;
import com.agrimarket.agrimarket.entity.Buyer;
import com.agrimarket.agrimarket.entity.Cart;
import com.agrimarket.agrimarket.entity.Farmer;
import com.agrimarket.agrimarket.entity.User;
import com.agrimarket.agrimarket.repository.BuyerRepository;
import com.agrimarket.agrimarket.repository.CartRepository;
import com.agrimarket.agrimarket.repository.FarmerRepository;
import com.agrimarket.agrimarket.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FarmerRepository farmerRepository;

    @Autowired
    private BuyerRepository buyerRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider tokenProvider;

    public Map<String, Object> authenticateUser(String email, String password) {
        logger.info("Attempting to authenticate user with email: {}", email);

        try {
            // First check if user exists and is active
            Optional<User> userOptional = userRepository.findByEmail(email);
            if (!userOptional.isPresent()) {
                logger.warn("User not found with email: {}", email);
                throw new BadCredentialsException("Invalid email or password");
            }

            User user = userOptional.get();
            logger.info("Found user: {} with role: {}", user.getEmail(), user.getRole());

            // Check if account is active
            if (!user.getIsActive()) {
                logger.warn("User account is inactive: {}", email);
                throw new BadCredentialsException("Account is deactivated");
            }

            // Create authentication token
            UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(email, password);

            // Authenticate
            Authentication authentication = authenticationManager.authenticate(authToken);
            logger.info("Authentication successful for user: {}", email);

            SecurityContextHolder.getContext().setAuthentication(authentication);
            String jwt = tokenProvider.generateToken(authentication);

            CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
            User authenticatedUser = userRepository.findById(userPrincipal.getId())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            String welcomeMessage = getWelcomeMessage(authenticatedUser.getRole(), authenticatedUser.getFirstName());

            return Map.of(
                    "success", true,
                    "token", jwt,
                    "type", "Bearer",
                    "user", new UserDTO(authenticatedUser),
                    "message", welcomeMessage
            );

        } catch (AuthenticationException e) {
            logger.error("Authentication failed for email: {} - {}", email, e.getMessage());
            throw new RuntimeException("Invalid email or password");
        } catch (Exception e) {
            logger.error("Unexpected error during authentication: ", e);
            throw new RuntimeException("Authentication failed due to server error");
        }
    }

    public UserDTO registerUser(String firstName, String lastName, String email,
                                String password, String phoneNumber, User.Role role,
                                Map<String, Object> additionalData) {

        logger.info("Registering new user with email: {} and role: {}", email, role);

        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email is already taken!");
        }

        if (userRepository.existsByPhoneNumber(phoneNumber)) {
            throw new RuntimeException("Phone number is already taken!");
        }

        // Encode password
        String encodedPassword = passwordEncoder.encode(password);
        logger.debug("Password encoded successfully for user: {}", email);

        User user;

        if (role == User.Role.FARMER) {
            Farmer farmer = new Farmer(email, encodedPassword, firstName, lastName, phoneNumber,
                    (String) additionalData.get("farmName"),
                    (String) additionalData.get("farmAddress"));

            if (additionalData.containsKey("farmSize")) {
                farmer.setFarmSize((java.math.BigDecimal) additionalData.get("farmSize"));
            }
            if (additionalData.containsKey("farmingExperience")) {
                farmer.setFarmingExperience((Integer) additionalData.get("farmingExperience"));
            }
            if (additionalData.containsKey("organicCertified")) {
                farmer.setOrganicCertified((Boolean) additionalData.get("organicCertified"));
            }

            user = farmerRepository.save(farmer);
            logger.info("Farmer registered successfully: {}", email);

        } else {
            Buyer buyer = new Buyer(email, encodedPassword, firstName, lastName, phoneNumber);
            user = buyerRepository.save(buyer);

            // Create cart for buyer
            Cart cart = new Cart(buyer);
            cartRepository.save(cart);
            logger.info("Buyer registered successfully with cart: {}", email);
        }

        return new UserDTO(user);
    }

    public UserDTO getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();

        User user = userRepository.findById(userPrincipal.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        return new UserDTO(user);
    }

    public UserDTO updateProfile(Long userId, Map<String, Object> updates) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (updates.containsKey("firstName")) {
            user.setFirstName((String) updates.get("firstName"));
        }
        if (updates.containsKey("lastName")) {
            user.setLastName((String) updates.get("lastName"));
        }
        if (updates.containsKey("phoneNumber")) {
            user.setPhoneNumber((String) updates.get("phoneNumber"));
        }
        if (updates.containsKey("profileImageUrl")) {
            user.setProfileImageUrl((String) updates.get("profileImageUrl"));
        }

        user = userRepository.save(user);
        return new UserDTO(user);
    }

    public boolean changePassword(Long userId, String currentPassword, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            return false;
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        return true;
    }

    private String getWelcomeMessage(User.Role role, String firstName) {
        switch (role) {
            case FARMER:
                return String.format("Welcome back, %s! Ready to showcase your fresh produce?", firstName);
            case BUYER:
                return String.format("Welcome back, %s! Discover fresh produce from local farmers.", firstName);
            case ADMIN:
                return String.format("Welcome back, %s! Your admin dashboard awaits.", firstName);
            default:
                return String.format("Welcome back, %s!", firstName);
        }
    }
}
