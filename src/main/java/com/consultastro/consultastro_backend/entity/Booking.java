package com.consultastro.consultastro_backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "bookings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fullName;

    private String email;

    private String phone;

    private LocalDate dateOfBirth;

    private LocalTime birthTime;

    private String birthPlace;

    private String qualification;

    @Column(columnDefinition = "TEXT")
    private String question;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_id")
    private ConsultationService service;

    @Builder.Default
    private String paymentStatus = "PENDING";

    @Builder.Default
    private String bookingStatus = "PENDING";

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}