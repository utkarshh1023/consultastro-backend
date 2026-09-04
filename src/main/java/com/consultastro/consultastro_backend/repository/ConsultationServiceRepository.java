package com.consultastro.consultastro_backend.repository;

import com.consultastro.consultastro_backend.entity.ConsultationService;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConsultationServiceRepository extends JpaRepository<ConsultationService,Long> {

    boolean existsByTitleIgnoreCase(String title);
}