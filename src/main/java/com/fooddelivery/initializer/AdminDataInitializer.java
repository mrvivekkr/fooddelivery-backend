package com.fooddelivery.initializer;

import com.fooddelivery.model.User;
import com.fooddelivery.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AdminDataInitializer {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public static final String ADMIN_EMAIL = "admin@fooddelivery.com";

    @Value("${admin.default.password:admin123}")
    private String defaultAdminPassword;

    @PostConstruct
    public void init() {
        // Create built-in admin account if it doesn't exist
        if (userRepository.findByEmail(ADMIN_EMAIL).isEmpty()) {
            User admin = new User();
            admin.setEmail(ADMIN_EMAIL);
            admin.setPassword(passwordEncoder.encode(defaultAdminPassword));
            admin.setName("System Administrator");
            admin.setRole(User.Role.ADMIN);
            userRepository.save(admin);
        }
    }
}

