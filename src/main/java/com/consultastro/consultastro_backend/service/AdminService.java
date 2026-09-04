package com.consultastro.consultastro_backend.service;

import com.consultastro.consultastro_backend.dto.LoginRequest;
import com.consultastro.consultastro_backend.dto.LoginResponse;
import org.springframework.stereotype.Service;


public interface AdminService {

    LoginResponse login(LoginRequest request);
}
