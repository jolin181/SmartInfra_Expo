package com.smartinfra;

import com.smartinfra.model.User;
import com.smartinfra.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class SuperAdminInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        String superAdminEmail = "superadmin@smartinfra.com";
        
        if (!userRepository.existsByEmail(superAdminEmail)) {
            log.info("Super admin account not found. Generating new super admin...");
            
            String generatedPassword = "admin123";
            
            User superAdmin = new User();
            superAdmin.setEmail(superAdminEmail);
            superAdmin.setPassword(passwordEncoder.encode(generatedPassword));
            superAdmin.setFullName("Super Admin");
            superAdmin.setRole("superadmin");
            
            userRepository.save(superAdmin);
            
            log.info("=================================================");
            log.info("SUPER ADMIN ACCOUNT CREATED");
            log.info("Email: " + superAdminEmail);
            log.info("Password: " + generatedPassword);
            log.info("=================================================");
            
            System.setProperty("superadmin.password", generatedPassword); // For test script access
        }
    }
}
