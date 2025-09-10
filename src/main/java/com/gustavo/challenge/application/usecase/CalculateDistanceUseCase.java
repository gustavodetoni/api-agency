package com.gustavo.challenge.application.usecase;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Component;

import com.gustavo.challenge.application.port.out.AgencyRepositoryPort;
import com.gustavo.challenge.application.port.shared.CachePort;
import com.gustavo.challenge.application.shared.UseCase;
import com.gustavo.challenge.domain.model.Agency;
import com.gustavo.challenge.infrastructure.web.dto.request.DistanceRequest;
import com.gustavo.challenge.infrastructure.web.dto.response.DistancePageResponse;
import com.gustavo.challenge.infrastructure.web.dto.response.DistanceResponse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class CalculateDistanceUseCase implements UseCase<DistanceRequest, DistancePageResponse> {

    private final AgencyRepositoryPort agencyRepositoryPort;
    private final CachePort cachePort;

    private static final String AGENCIES_CACHE_KEY = "agencies:all";

    @Override
    public DistancePageResponse execute(DistanceRequest request) {
        log.info("Iniciando cálculo de distâncias para posição: ({}, {})", request.getUserX(), request.getUserY());

        List<Agency> agencies = cachePort.getDataWithRequestControl(
                AGENCIES_CACHE_KEY,
                this::loadAgenciesFromDatabase,
                Agency.class);

        String cacheStatus = cachePort.getCacheStatus(AGENCIES_CACHE_KEY);

        List<DistanceResponse> distances = agencies.stream()
                .map(agency -> calculateDistanceToAgency(agency, request.getUserX(), request.getUserY()))
                .sorted(Comparator.comparing(DistanceResponse::getDistance))
                .toList();

        int totalElements = distances.size();
        int startIndex = request.getPage() * request.getSize();
        int endIndex = Math.min(startIndex + request.getSize(), totalElements);

        List<DistanceResponse> pageContent = distances.subList(startIndex, endIndex);

        log.info("Cálculo de distâncias concluído. {} agências processadas", agencies.size());

        return new DistancePageResponse(
                pageContent,
                request.getPage(),
                request.getSize(),
                totalElements,
                cacheStatus);
    }

    private List<Agency> loadAgenciesFromDatabase() {
        log.info("Buscando todas as agências do banco de dados");
        return agencyRepositoryPort.findAll();
    }

    private DistanceResponse calculateDistanceToAgency(Agency agency, BigDecimal userX, BigDecimal userY) {
        BigDecimal distance = euclidean(userX, userY, agency.getPosX(), agency.getPosY());
        return new DistanceResponse(agency.getName(), distance);
    }

    private BigDecimal euclidean(BigDecimal x1, BigDecimal y1, BigDecimal x2, BigDecimal y2) {
        BigDecimal dx = x1.subtract(x2);
        BigDecimal dy = y1.subtract(y2);
        BigDecimal sum = dx.pow(2).add(dy.pow(2));
        return BigDecimal.valueOf(Math.sqrt(sum.doubleValue())).setScale(6, RoundingMode.HALF_UP);
    }
}
