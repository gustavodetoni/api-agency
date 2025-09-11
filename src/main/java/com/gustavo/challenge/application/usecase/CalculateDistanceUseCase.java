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

        List<Agency> agencies = cachePort.findAllWithCache(
                AGENCIES_CACHE_KEY,
                () -> {
                    log.info("Carregando agências diretamente do banco de dados");
                    return agencyRepositoryPort.findAll();
                },
                Agency.class);

        String cacheStatus = cachePort.getCacheStatus(AGENCIES_CACHE_KEY);

        List<DistanceResponse> allDistances = agencies.stream()
                .map(agency -> {
                    BigDecimal dx = request.getUserX().subtract(agency.getPosX());
                    BigDecimal dy = request.getUserY().subtract(agency.getPosY());
                    BigDecimal sum = dx.pow(2).add(dy.pow(2));
                    BigDecimal distance = BigDecimal.valueOf(Math.sqrt(sum.doubleValue()))
                            .setScale(6, RoundingMode.HALF_UP);

                    return new DistanceResponse(agency.getName(), distance);
                })
                .sorted(Comparator.comparing(DistanceResponse::getDistance))
                .toList();

        int total = allDistances.size();
        int fromIndex = Math.min(request.getPage() * request.getSize(), total);
        int toIndex = Math.min(fromIndex + request.getSize(), total);
        List<DistanceResponse> content = allDistances.subList(fromIndex, toIndex);

        log.info("Cálculo de distâncias concluído. Total de agências processadas: {}", agencies.size());

        DistancePageResponse response = new DistancePageResponse(
                content,
                request.getPage(),
                request.getSize(),
                total,
                cacheStatus);

        return response;
    }
}
