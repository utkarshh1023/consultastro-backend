package com.consultastro.consultastro_backend.service;

import com.consultastro.consultastro_backend.dto.PaymentRequest;
import com.consultastro.consultastro_backend.dto.PaymentResponse;
import com.consultastro.consultastro_backend.dto.PaymentVerifyRequest;

public interface PaymentService {

    PaymentResponse createOrder(
            PaymentRequest request
    ) throws Exception;

    String verifyPayment(
            PaymentVerifyRequest request
    ) throws Exception;
}