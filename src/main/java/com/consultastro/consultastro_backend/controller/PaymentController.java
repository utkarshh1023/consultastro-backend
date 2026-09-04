package com.consultastro.consultastro_backend.controller;

import com.consultastro.consultastro_backend.dto.PaymentRequest;
import com.consultastro.consultastro_backend.dto.PaymentResponse;
import com.consultastro.consultastro_backend.dto.PaymentVerifyRequest;
import com.consultastro.consultastro_backend.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;


    @PostMapping("/create-order")
    public PaymentResponse createOrder(
            @RequestBody PaymentRequest request
    ) throws Exception {

        return paymentService.createOrder(request);
    }


    @PostMapping("/verify")
    public String verifyPayment(
            @RequestBody PaymentVerifyRequest request
    ) throws Exception {

        return paymentService.verifyPayment(request);
    }
}