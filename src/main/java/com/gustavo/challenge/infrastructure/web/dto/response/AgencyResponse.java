package com.gustavo.challenge.infrastructure.web.dto.response;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgencyResponse {
    private UUID id;
    private String name;
    private BigDecimal posX;
    private BigDecimal posY;
    private ZonedDateTime createdAt;
    private ZonedDateTime updatedAt;
}