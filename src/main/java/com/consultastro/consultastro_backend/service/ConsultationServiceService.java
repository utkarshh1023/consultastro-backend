package com.consultastro.consultastro_backend.service;

import com.consultastro.consultastro_backend.dto.ServiceRequest;
import com.consultastro.consultastro_backend.dto.ServiceResponse;

import java.util.List;

public interface ConsultationServiceService {

    ServiceResponse create(ServiceRequest request);

    List<ServiceResponse> getAll();

    ServiceResponse getById(Long id);

    ServiceResponse update(Long id,ServiceRequest request);

    void delete(Long id);

    ServiceResponse changeStatus(Long id, Boolean active);

}