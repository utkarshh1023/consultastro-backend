package com.consultastro.consultastro_backend.service.impl;

import com.consultastro.consultastro_backend.dto.ServiceRequest;
import com.consultastro.consultastro_backend.dto.ServiceResponse;
import com.consultastro.consultastro_backend.entity.ConsultationService;
import com.consultastro.consultastro_backend.exception.ResourceNotFoundException;
import com.consultastro.consultastro_backend.repository.ConsultationServiceRepository;
import com.consultastro.consultastro_backend.service.ConsultationServiceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ConsultationServiceServiceImpl
        implements ConsultationServiceService {

    private final ConsultationServiceRepository repository;


    @Override
    public ServiceResponse create(ServiceRequest request) {

        ConsultationService service =
                new ConsultationService();

        service.setTitle(request.getTitle());

        service.setDescription(
                request.getDescription()
        );

        service.setPrice(
                request.getPrice()
        );

        service.setDuration(
                request.getDuration()
        );

        service.setImageUrl(
                request.getImageUrl()
        );

        service.setActive(true);

        ConsultationService saved =
                repository.save(service);

        return convertToResponse(saved);
    }


    @Override
    public List<ServiceResponse> getAll() {

        return repository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }


    @Override
    public ServiceResponse getById(Long id) {

        ConsultationService service =
                repository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Service Not Found"
                                )
                        );

        return convertToResponse(service);
    }


    @Override
    public ServiceResponse update(
            Long id,
            ServiceRequest request
    ) {

        ConsultationService service =
                repository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Service Not Found"
                                )
                        );

        service.setTitle(
                request.getTitle()
        );

        service.setDescription(
                request.getDescription()
        );

        service.setPrice(
                request.getPrice()
        );

        service.setDuration(
                request.getDuration()
        );

        service.setImageUrl(
                request.getImageUrl()
        );

        ConsultationService updated =
                repository.save(service);

        return convertToResponse(updated);
    }


    @Override
    public void delete(Long id) {

        ConsultationService service =
                repository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Service Not Found"
                                )
                        );

        repository.delete(service);
    }


    @Override
    public ServiceResponse changeStatus(
            Long id,
            Boolean active
    ) {

        ConsultationService service =
                repository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Service Not Found"
                                )
                        );

        service.setActive(active);

        ConsultationService updated =
                repository.save(service);

        return convertToResponse(updated);
    }


    private ServiceResponse convertToResponse(
            ConsultationService service
    ) {

        return ServiceResponse.builder()

                .id(service.getId())

                .title(service.getTitle())

                .description(
                        service.getDescription()
                )

                .price(service.getPrice())

                .duration(service.getDuration())

                .imageUrl(
                        service.getImageUrl()
                )

                .active(service.getActive())

                .build();
    }
}