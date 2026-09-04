package com.consultastro.consultastro_backend.dto;
// com.consultastro.consultastro_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class LoginResponse {

    private String token;

    private String message;

}