package com.gustavo.challenge.application.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.gustavo.challenge.domain.model.Agency;
import com.gustavo.challenge.domain.repository.AgencyRepository;
import com.gustavo.challenge.infrastructure.dto.AgencyRequest;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class AgencyService {

    private final AgencyRepository agencyRepository;
    private final CacheService cacheService;
    private static final String AGENCIES_CACHE_KEY = "agencies:all";

    public List<Agency> getAllAgencies() {
        return cacheService.getDataWithRequestControl(
                AGENCIES_CACHE_KEY,
                () -> {
                    log.info("Buscando todas as agências do banco de dados");
                    return agencyRepository.findAll();
                },
                Agency.class);
    }

    public void invalidateAgenciesCache() {
        cacheService.evictCache(AGENCIES_CACHE_KEY);
    }

    public String getAgenciesCacheStatus() {
        return cacheService.getCacheStatus(AGENCIES_CACHE_KEY);
    }

    public void registerAgency(AgencyRequest request) {
        if (agencyRepository.existsByName(request.getName())) {
            log.warn("Tentativa de cadastro de agência com nome duplicado: {}", request.getName());
            throw new IllegalArgumentException("Já existe uma agência com o nome: " + request.getName());
        }

        Agency agency = Agency.builder()
                .name(request.getName())
                .posX(request.getPosX())
                .posY(request.getPosY())
                .build();

        agencyRepository.save(agency);
        invalidateAgenciesCache();

        log.info("Nova agência cadastrada: {} - Cache invalidado", agency.getName());
    }
}