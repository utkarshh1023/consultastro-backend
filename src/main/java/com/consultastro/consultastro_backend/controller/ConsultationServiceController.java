package com.consultastro.consultastro_backend.controller;

import com.consultastro.consultastro_backend.dto.ServiceRequest;
import com.consultastro.consultastro_backend.dto.ServiceResponse;
import com.consultastro.consultastro_backend.dto.ServiceStatusRequest;
import com.consultastro.consultastro_backend.service.ConsultationServiceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1")
public class ConsultationServiceController {

    private final ConsultationServiceService service;

    @PostMapping("/admin/services")
    public ServiceResponse create(@Valid @RequestBody ServiceRequest request) {
        return service.create(request);
    }

    @GetMapping("/services")
    public List<ServiceResponse> getAll() {
        return service.getAll();
    }

    @GetMapping("/services/{id}")
    public ServiceResponse getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PutMapping("/admin/services/{id}")
    public ServiceResponse update(@PathVariable Long id,
                                  @Valid @RequestBody ServiceRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/admin/services/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
    @PatchMapping("/admin/services/{id}/status")
    public ServiceResponse changeStatus(
            @PathVariable Long id,
            @RequestBody ServiceStatusRequest request){

        return service.changeStatus(id,request.getActive());

    }
}