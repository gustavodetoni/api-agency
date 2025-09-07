package com.gustavo.challenge.application.usecase;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import com.gustavo.challenge.application.service.AgencyService;
import com.gustavo.challenge.domain.model.Agency;
import com.gustavo.challenge.infrastructure.dto.DistanceResponse;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class CalculateDistanceUseCase {

    private final AgencyService agencyService;

    public Page<DistanceResponse> execute(BigDecimal userX, BigDecimal userY, int page, int size) {
        List<Agency> agencies = agencyService.getAllAgencies();

        List<DistanceResponse> distanceResponses = agencies.stream()
                .map(agency -> {
                    BigDecimal distance = calculateEuclideanDistance(userX, userY, agency.getPosX(), agency.getPosY());
                    return new DistanceResponse(agency.getName(), distance);
                })
                .sorted((a, b) -> a.getDistance().compareTo(b.getDistance()))
                .collect(Collectors.toList());

        Pageable pageable = PageRequest.of(page, size);
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), distanceResponses.size());

        List<DistanceResponse> pageContent = distanceResponses.subList(start, end);

        var response = new PageImpl<>(pageContent, pageable, distanceResponses.size());

        return response;
    }

    private BigDecimal calculateEuclideanDistance(BigDecimal x1, BigDecimal y1, BigDecimal x2, BigDecimal y2) {
        BigDecimal deltaX = x1.subtract(x2);
        BigDecimal deltaY = y1.subtract(y2);

        BigDecimal deltaXSquared = deltaX.multiply(deltaX);
        BigDecimal deltaYSquared = deltaY.multiply(deltaY);

        BigDecimal sum = deltaXSquared.add(deltaYSquared);

        var response = BigDecimal.valueOf(Math.sqrt(sum.doubleValue())).setScale(6, RoundingMode.HALF_UP);

        return response;
    }
}