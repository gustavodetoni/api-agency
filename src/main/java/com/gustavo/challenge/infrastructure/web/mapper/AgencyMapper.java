package com.gustavo.challenge.infrastructure.web.mapper;

import org.springframework.stereotype.Component;

import com.gustavo.challenge.domain.model.Agency;
import com.gustavo.challenge.infrastructure.web.dto.request.AgencyRequest;
import com.gustavo.challenge.infrastructure.web.dto.response.AgencyResponse;

@Component
public class AgencyMapper {

    public AgencyResponse toResponse(Agency agency) {
        if (agency == null) {
            return null;
        }

        return AgencyResponse.builder()
                .id(agency.getId())
                .name(agency.getName())
                .posX(agency.getPosX())
                .posY(agency.getPosY())
                .createdAt(agency.getCreatedAt())
                .updatedAt(agency.getUpdatedAt())
                .build();
    }

    public Agency toEntity(AgencyRequest request) {
        if (request == null) {
            return null;
        }

        return Agency.builder()
                .name(request.getName())
                .posX(request.getPosX())
                .posY(request.getPosY())
                .build();
    }
}