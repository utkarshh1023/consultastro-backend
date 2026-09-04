package com.consultastro.consultastro_backend.controller;

import com.consultastro.consultastro_backend.dto.BookingRequest;
import com.consultastro.consultastro_backend.dto.BookingResponse;
import com.consultastro.consultastro_backend.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    public BookingResponse createBooking(
            @Valid @RequestBody BookingRequest request
    ) {

        return bookingService.createBooking(request);
    }
}