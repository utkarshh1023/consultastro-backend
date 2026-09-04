package com.consultastro.consultastro_backend.mapper;

import com.consultastro.consultastro_backend.dto.BookingResponse;
import com.consultastro.consultastro_backend.entity.Booking;
import org.springframework.stereotype.Component;

@Component
public class BookingMapper {

    public BookingResponse toResponse(Booking booking) {

        return BookingResponse.builder()
                .bookingId(booking.getId())
                .fullName(booking.getFullName())
                .email(booking.getEmail())
                .phone(booking.getPhone())
                .birthPlace(booking.getBirthPlace())
                .qualification(booking.getQualification())
                .question(booking.getQuestion())
                .serviceName(booking.getService().getTitle())
                .servicePrice(booking.getService().getPrice().doubleValue())
                .paymentStatus(booking.getPaymentStatus())
                .bookingStatus(booking.getBookingStatus())
                .build();
    }
}