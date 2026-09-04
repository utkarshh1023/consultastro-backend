package com.consultastro.consultastro_backend.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
public class ServiceResponse {

    private Long id;

    private String title;

    private String description;

    private BigDecimal price;

    private Integer duration;

    private String imageUrl;

    private Boolean active;

}
