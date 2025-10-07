package com.agrimarket.agrimarket.Security;

import com.agrimarket.agrimarket.entity.User;
import com.agrimarket.agrimarket.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private static final Logger logger = LoggerFactory.getLogger(CustomUserDetailsService.class);

    @Autowired
    UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        logger.info("Loading user by email: {}", email);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> {
                    logger.error("User not found with email: {}", email);
                    return new UsernameNotFoundException("User not found with email: " + email);
                });

        logger.info("User found: {} with role: {}", user.getEmail(), user.getRole());

        // Check if user is active
        if (!user.getIsActive()) {
            logger.warn("User account is inactive: {}", email);
            throw new UsernameNotFoundException("User account is deactivated");
        }

        CustomUserPrincipal userPrincipal = CustomUserPrincipal.create(user);
        logger.info("CustomUserPrincipal created successfully for: {}", email);

        return userPrincipal;
    }

    public UserDetails loadUserById(Long id) {
        logger.info("Loading user by id: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> {
                    logger.error("User not found with id: {}", id);
                    return new UsernameNotFoundException("User not found with id: " + id);
                });

        return CustomUserPrincipal.create(user);
    }
}
