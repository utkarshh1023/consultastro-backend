package com.consultastro.consultastro_backend.repository;

import com.consultastro.consultastro_backend.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository extends JpaRepository<Booking,Long> {
}