package com.consultastro.consultastro_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class PaymentResponse {

    private String orderId;

    private Integer amount;

    private String currency;
}