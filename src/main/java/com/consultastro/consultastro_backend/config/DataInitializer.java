package com.consultastro.consultastro_backend.config;

import com.consultastro.consultastro_backend.entity.ConsultationService;
import com.consultastro.consultastro_backend.repository.ConsultationServiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final ConsultationServiceRepository repository;

    @Override
    public void run(String... args) {

        if (repository.count() > 0) {

            return;

        }

        saveService(
                "Career Consultation",
                "Get detailed career guidance based on your horoscope.",
                new BigDecimal("999"),
                60,
                "career.jpg"
        );

        saveService(
                "Marriage Consultation",
                "Marriage timing, compatibility and relationship guidance.",
                new BigDecimal("1499"),
                60,
                "marriage.jpg"
        );

        saveService(
                "Business Consultation",
                "Business growth and financial stability guidance.",
                new BigDecimal("1999"),
                60,
                "/business.jpg"
        );

        saveService(
                "Health Consultation",
                "Health related astrology consultation.",
                new BigDecimal("799"),
                45,
                "health.jpg"
        );

        saveService(
                "Education Consultation",
                "Education and competitive exam guidance.",
                new BigDecimal("899"),
                45,
                "education.jpg"
        );

        saveService(
                "Foreign Settlement Consultation",
                "Foreign travel, work visa and settlement guidance.",
                new BigDecimal("2499"),
                60,
                "foreign.jpg"
        );

    }

    private void saveService(
            String title,
            String description,
            BigDecimal price,
            Integer duration,
            String imageUrl
    ) {

        ConsultationService service = new ConsultationService();

        service.setTitle(title);
        service.setDescription(description);
        service.setPrice(price);
        service.setDuration(duration);
        service.setImageUrl(imageUrl);
        service.setActive(true);

        repository.save(service);

    }

}