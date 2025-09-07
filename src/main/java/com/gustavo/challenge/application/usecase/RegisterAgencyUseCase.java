package com.gustavo.challenge.application.usecase;

import org.springframework.stereotype.Component;

import com.gustavo.challenge.application.service.AgencyService;
import com.gustavo.challenge.infrastructure.dto.AgencyRequest;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class RegisterAgencyUseCase {

    private final AgencyService agencyService;

    public void execute(AgencyRequest request) {
        log.info("Iniciando cadastro de nova agência: {}", request.getName());
        
        agencyService.registerAgency(request);
        
        log.info("Agência cadastrada com sucesso: {}", request.getName());
    }
}