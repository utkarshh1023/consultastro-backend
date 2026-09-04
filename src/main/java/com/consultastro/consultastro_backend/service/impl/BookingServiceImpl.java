package com.consultastro.consultastro_backend.service.impl;

import com.consultastro.consultastro_backend.dto.BookingRequest;
import com.consultastro.consultastro_backend.dto.BookingResponse;
import com.consultastro.consultastro_backend.entity.Booking;
import com.consultastro.consultastro_backend.entity.ConsultationService;
import com.consultastro.consultastro_backend.exception.ResourceNotFoundException;
import com.consultastro.consultastro_backend.mapper.BookingMapper;
import com.consultastro.consultastro_backend.repository.BookingRepository;
import com.consultastro.consultastro_backend.repository.ConsultationServiceRepository;
import com.consultastro.consultastro_backend.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final ConsultationServiceRepository consultationServiceRepository;
    private final BookingMapper bookingMapper;

    @Override
    public BookingResponse createBooking(BookingRequest request) {

        ConsultationService service = consultationServiceRepository.findById(request.getServiceId())
                .orElseThrow(() -> new ResourceNotFoundException("Service Not Found"));

        Booking booking = Booking.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .dateOfBirth(request.getDateOfBirth())
                .birthTime(request.getBirthTime())
                .birthPlace(request.getBirthPlace())
                .qualification(request.getQualification())
                .question(request.getQuestion())
                .service(service)
                .build();

        bookingRepository.save(booking);

        return bookingMapper.toResponse(booking);

    }

    @Override
    public List<BookingResponse> getAllBookings() {

        return bookingRepository.findAll()
                .stream()
                .map(bookingMapper::toResponse)
                .toList();

    }

    @Override
    public BookingResponse getBookingById(Long id) {

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking Not Found"));

        return bookingMapper.toResponse(booking);

    }
    @Override
    public BookingResponse updateBookingStatus(Long id, String status) {

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking Not Found"));

        booking.setBookingStatus(status);

        bookingRepository.save(booking);

        return bookingMapper.toResponse(booking);

    }

}