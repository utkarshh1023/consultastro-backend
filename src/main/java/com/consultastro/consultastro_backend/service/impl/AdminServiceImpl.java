package com.consultastro.consultastro_backend.service.impl;

import com.consultastro.consultastro_backend.dto.LoginRequest;
import com.consultastro.consultastro_backend.dto.LoginResponse;
import com.consultastro.consultastro_backend.entity.Admin;
import com.consultastro.consultastro_backend.repository.AdminRepository;
import com.consultastro.consultastro_backend.security.JwtUtil;
import com.consultastro.consultastro_backend.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Override
    public LoginResponse login(LoginRequest request) {

        Admin admin = adminRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new RuntimeException("Invalid Email or Password")
                );

        if (!passwordEncoder.matches(
                request.getPassword(),
                admin.getPassword()
        )) {
            throw new RuntimeException("Invalid Email or Password");
        }

        if (!"ADMIN".equalsIgnoreCase(admin.getRole())) {
            throw new RuntimeException("Access Denied");
        }

        String token = jwtUtil.generateToken(
                admin.getEmail(),
                admin.getRole()
        );

        return new LoginResponse(
                token,
                "Login Successful"
        );
    }
}