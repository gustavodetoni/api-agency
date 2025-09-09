package com.gustavo.challenge.application.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.gustavo.challenge.domain.exception.AlreadyExistsException;
import com.gustavo.challenge.domain.model.Agency;
import com.gustavo.challenge.domain.repository.AgencyRepository;
import com.gustavo.challenge.infrastructure.web.dto.request.AgencyRequest;
import com.gustavo.challenge.infrastructure.web.mapper.AgencyMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class AgencyService {

    private final AgencyRepository agencyRepository;
    private final CacheService cacheService;
    private final AgencyMapper agencyMapper;

    private static final String AGENCIES_CACHE_KEY = "agencies:all";

    public List<Agency> getAllAgencies() {
        return cacheService.getDataWithRequestControl(
                AGENCIES_CACHE_KEY,
                this::loadAgenciesFromDatabase,
                Agency.class);
    }

    public Agency registerAgency(AgencyRequest request) {
        validateDuplicateName(request.getName());

        Agency agency = agencyMapper.toEntity(request);
        agencyRepository.save(agency);

        invalidateAgenciesCache();
        log.info("Nova agência cadastrada: {} - Cache invalidado", agency.getName());

        return agency;
    }

    public void invalidateAgenciesCache() {
        cacheService.evictCache(AGENCIES_CACHE_KEY);
    }

    public String getAgenciesCacheStatus() {
        return cacheService.getCacheStatus(AGENCIES_CACHE_KEY);
    }

    private List<Agency> loadAgenciesFromDatabase() {
        log.info("Buscando todas as agências do banco de dados");
        return agencyRepository.findAll();
    }

    private void validateDuplicateName(String name) {
        if (agencyRepository.existsByName(name)) {
            log.warn("Tentativa de cadastro de agência com nome duplicado: {}", name);
            throw new AlreadyExistsException("Já existe uma agência com o nome " + name);
        }
    }
}
