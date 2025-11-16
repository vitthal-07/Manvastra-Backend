package com.manvastra.config;

import com.manvastra.entity.User;
import com.manvastra.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

        private final UserRepository userRepository;
        private final PasswordEncoder passwordEncoder;

        @Override
        public void run(String... args) throws Exception {
                initializeAdminUser();
        }

        private void initializeAdminUser() {
                if (!userRepository.existsByEmail("admin@manvastra.com")) {
                        User admin = new User();
                        admin.setName("Admin User");
                        admin.setEmail("admin@manvastra.com");
                        admin.setPassword(passwordEncoder.encode("admin123")); // Password: admin123
                        admin.setRole(User.Role.ADMIN);
                        userRepository.save(admin);
                        System.out.println("Admin user created: admin@manvastra.com / admin123");
                }
        }
}