package com.gustavo.challenge.application.usecase;

import org.springframework.stereotype.Component;

import com.gustavo.challenge.application.port.out.AgencyRepositoryPort;
import com.gustavo.challenge.application.port.shared.CachePort;
import com.gustavo.challenge.application.shared.UseCase;
import com.gustavo.challenge.domain.exception.AlreadyExistsException;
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

    private final AgencyRepositoryPort agencyRepositoryPort;
    private final CachePort cachePort;
    private final AgencyMapper agencyMapper;

    private static final String AGENCIES_CACHE_KEY = "agencies:all";

    @Override
    public AgencyResponse execute(AgencyRequest request) {
        log.info("Iniciando cadastro de nova agência: {}", request.getName());

        validateDuplicateName(request.getName());

        Agency agency = agencyMapper.toEntity(request);
        Agency savedAgency = agencyRepositoryPort.save(agency);

        invalidateAgenciesCache();
        log.info("Agência cadastrada com sucesso: {} - ID: {}", savedAgency.getName(), savedAgency.getId());

        return agencyMapper.toResponse(savedAgency);
    }

    private void validateDuplicateName(String name) {
        if (agencyRepositoryPort.existsByName(name)) {
            log.warn("Tentativa de cadastro de agência com nome duplicado: {}", name);
            throw new AlreadyExistsException("Já existe uma agência com o nome " + name);
        }
    }

    private void invalidateAgenciesCache() {
        cachePort.evictCache(AGENCIES_CACHE_KEY);
    }
}
