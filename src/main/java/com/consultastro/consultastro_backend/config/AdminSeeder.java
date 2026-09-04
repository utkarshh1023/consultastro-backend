package com.consultastro.consultastro_backend.config;

import com.consultastro.consultastro_backend.entity.Admin;
import com.consultastro.consultastro_backend.repository.AdminRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AdminSeeder implements CommandLineRunner {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        if (adminRepository.findByEmail("admin@consultastro.com").isEmpty()) {

            Admin admin = Admin.builder()
                    .name("Admin")
                    .email("admin@consultastro.com")
                    .password(passwordEncoder.encode("admin123"))
                    .role("ADMIN")
                    .build();

            adminRepository.save(admin);

            System.out.println("Default Admin Created");
        }

    }
}