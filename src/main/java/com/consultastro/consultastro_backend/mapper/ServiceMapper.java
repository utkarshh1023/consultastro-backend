package com.consultastro.consultastro_backend.mapper;

import com.consultastro.consultastro_backend.dto.ServiceRequest;
import com.consultastro.consultastro_backend.dto.ServiceResponse;
import com.consultastro.consultastro_backend.entity.ConsultationService;
import org.springframework.stereotype.Component;

@Component
public class ServiceMapper {

    public ConsultationService toEntity(ServiceRequest request) {

        ConsultationService service = new ConsultationService();

        service.setTitle(request.getTitle());
        service.setDescription(request.getDescription());
        service.setPrice(request.getPrice());
        service.setDuration(request.getDuration());
        service.setImageUrl(request.getImageUrl());

        return service;
    }

    public ServiceResponse toResponse(ConsultationService service) {

        return ServiceResponse.builder()
                .id(service.getId())
                .title(service.getTitle())
                .description(service.getDescription())
                .price(service.getPrice())
                .duration(service.getDuration())
                .imageUrl(service.getImageUrl())
                .active(service.getActive())
                .build();
    }

    public void updateEntity(ServiceRequest request,
                             ConsultationService service) {

        service.setTitle(request.getTitle());
        service.setDescription(request.getDescription());
        service.setPrice(request.getPrice());
        service.setDuration(request.getDuration());
        service.setImageUrl(request.getImageUrl());
    }
}