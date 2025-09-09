package com.gustavo.challenge.infrastructure.web.dto.request;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DistanceRequest {
    private BigDecimal userX;
    private BigDecimal userY;
    private int page;
    private int size;
}