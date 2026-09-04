package com.consultastro.consultastro_backend.service;

import com.consultastro.consultastro_backend.dto.BookingRequest;
import com.consultastro.consultastro_backend.dto.BookingResponse;

import java.util.List;

public interface BookingService {

    BookingResponse createBooking(BookingRequest request);

    List<BookingResponse> getAllBookings();

    BookingResponse getBookingById(Long id);

    BookingResponse updateBookingStatus(Long id,String status);

}