package com.gustavo.challenge.infrastructure.web.dto.response;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DistanceResponse {
    private String name;
    private BigDecimal distance;
}