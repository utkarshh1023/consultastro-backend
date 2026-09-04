package com.consultastro.consultastro_backend.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
public class BookingRequest {

    private String fullName;

    private String email;

    private String phone;

    private LocalDate dateOfBirth;

    private LocalTime birthTime;

    private String birthPlace;

    private String qualification;

    private String question;

    private Long serviceId;

}