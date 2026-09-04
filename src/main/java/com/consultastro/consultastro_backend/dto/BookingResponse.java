package com.consultastro.consultastro_backend.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class BookingResponse {

    private Long bookingId;

    private String fullName;

    private String email;

    private String phone;

    private String birthPlace;

    private String qualification;

    private String question;

    private String serviceName;

    private Double servicePrice;

    private String paymentStatus;

    private String bookingStatus;

}