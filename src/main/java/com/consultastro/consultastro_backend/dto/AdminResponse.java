package com.consultastro.consultastro_backend.dto;



import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class AdminResponse {

    private Long id;

    private String name;

    private String email;

    private String role;

}