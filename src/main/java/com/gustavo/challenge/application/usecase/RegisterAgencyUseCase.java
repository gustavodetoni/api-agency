package com.gustavo.challenge.application.usecase;

import org.springframework.stereotype.Component;

import com.gustavo.challenge.application.service.AgencyService;
import com.gustavo.challenge.application.shared.UseCase;
import com.gustavo.challenge.domain.model.Agency;
import com.gustavo.challenge.infrastructure.web.dto.request.AgencyRequest;
import com.gustavo.challenge.infrastructure.web.dto.response.AgencyResponse;
import com.gustavo.challenge.infrastructure.web.mapper.AgencyMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class RegisterAgencyUseCase implements UseCase<AgencyRequest, AgencyResponse> {

    private final AgencyService agencyService;
    private final AgencyMapper agencyMapper;

    @Override
    public AgencyResponse execute(AgencyRequest request) {
        log.info("Iniciando cadastro de nova agência: {}", request.getName());

        Agency agency = agencyService.registerAgency(request);

        log.info("Agência cadastrada com sucesso: {} - ID: {}", agency.getName(), agency.getId());
        return agencyMapper.toResponse(agency);
    }
}
