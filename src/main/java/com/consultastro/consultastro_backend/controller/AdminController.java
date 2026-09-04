package com.consultastro.consultastro_backend.controller;

import com.consultastro.consultastro_backend.dto.BookingResponse;
import com.consultastro.consultastro_backend.dto.BookingStatusRequest;
import com.consultastro.consultastro_backend.dto.LoginRequest;
import com.consultastro.consultastro_backend.dto.LoginResponse;
import com.consultastro.consultastro_backend.service.AdminService;
import com.consultastro.consultastro_backend.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final BookingService bookingService;

    @PostMapping("/login")
    public LoginResponse login(
            @Valid @RequestBody LoginRequest request
    ) {

        return adminService.login(request);
    }

    @GetMapping("/bookings")
    public List<BookingResponse> getAllBookings() {

        return bookingService.getAllBookings();
    }

    @GetMapping("/bookings/{id}")
    public BookingResponse getBooking(
            @PathVariable Long id
    ) {

        return bookingService.getBookingById(id);
    }

    @PatchMapping("/bookings/{id}/status")
    public BookingResponse updateBookingStatus(
            @PathVariable Long id,
            @RequestBody BookingStatusRequest request
    ) {

        return bookingService.updateBookingStatus(
                id,
                request.getBookingStatus()
        );
    }
}