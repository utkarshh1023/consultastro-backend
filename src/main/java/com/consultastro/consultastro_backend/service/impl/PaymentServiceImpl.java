package com.consultastro.consultastro_backend.service.impl;

import com.consultastro.consultastro_backend.dto.PaymentRequest;
import com.consultastro.consultastro_backend.dto.PaymentResponse;
import com.consultastro.consultastro_backend.dto.PaymentVerifyRequest;
import com.consultastro.consultastro_backend.entity.Booking;
import com.consultastro.consultastro_backend.exception.ResourceNotFoundException;
import com.consultastro.consultastro_backend.repository.BookingRepository;
import com.consultastro.consultastro_backend.service.PaymentService;
import com.razorpay.RazorpayClient;
import com.razorpay.Utils;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl
        implements PaymentService {

    private final RazorpayClient razorpayClient;

    private final BookingRepository bookingRepository;

    @Value("${razorpay.key.secret}")
    private String razorpaySecret;


    // =========================================
    // CREATE RAZORPAY ORDER
    // =========================================

    @Override
    @Transactional
    public PaymentResponse createOrder(
            PaymentRequest request
    ) throws Exception {

        Booking booking =
                bookingRepository
                        .findById(request.getBookingId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Booking Not Found"
                                )
                        );


        // Already paid booking ke liye
        // dobara order create nahi karna
        if ("PAID".equalsIgnoreCase(
                booking.getPaymentStatus()
        )) {

            throw new IllegalStateException(
                    "Booking is already paid"
            );
        }


        BigDecimal price =
                booking.getService().getPrice();


        // Razorpay amount paise me leta hai
        int amount =
                price.multiply(
                        BigDecimal.valueOf(100)
                ).intValueExact();


        JSONObject orderRequest =
                new JSONObject();

        orderRequest.put(
                "amount",
                amount
        );

        orderRequest.put(
                "currency",
                "INR"
        );

        orderRequest.put(
                "receipt",
                "booking_" +
                        booking.getId()
        );


        var order =
                razorpayClient.orders.create(
                        orderRequest
                );


        String orderId =
                order.get("id");


        return new PaymentResponse(
                orderId,
                amount,
                "INR"
        );
    }


    // =========================================
    // VERIFY PAYMENT
    // =========================================

    @Override
    public String verifyPayment(
            PaymentVerifyRequest request
    ) throws Exception {

        Booking booking =
                bookingRepository
                        .findById(request.getBookingId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Booking Not Found"
                                )
                        );


        // Required values check

        if (request.getRazorpayOrderId() == null ||
                request.getRazorpayPaymentId() == null ||
                request.getRazorpaySignature() == null) {

            throw new IllegalArgumentException(
                    "Payment verification data is incomplete"
            );
        }


        /*
         * Razorpay signature verify karta hai:
         *
         * order_id + "|" + payment_id
         *
         * using Razorpay secret.
         */

        JSONObject attributes =
                new JSONObject();

        attributes.put(
                "razorpay_order_id",
                request.getRazorpayOrderId()
        );

        attributes.put(
                "razorpay_payment_id",
                request.getRazorpayPaymentId()
        );

        attributes.put(
                "razorpay_signature",
                request.getRazorpaySignature()
        );


        boolean verified =
                Utils.verifyPaymentSignature(
                        attributes,
                        razorpaySecret
                );


        if (!verified) {

            throw new IllegalArgumentException(
                    "Invalid Razorpay payment signature"
            );
        }


        /*
         * Signature valid hai.
         * Abhi payment ko PAID mark kar sakte hain.
         */

        booking.setPaymentStatus("PAID");

        booking.setBookingStatus("CONFIRMED");

        bookingRepository.save(booking);


        return "Payment Verified Successfully";
    }
}