package com.gustavo.challenge.infrastructure.web.dto.request;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class AgencyRequest {
    private String name;
    private BigDecimal posX;
    private BigDecimal posY;
}