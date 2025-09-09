package com.gustavo.challenge.application.usecase;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Component;

import com.gustavo.challenge.application.service.AgencyService;
import com.gustavo.challenge.application.shared.Paginator;
import com.gustavo.challenge.application.shared.UseCase;
import com.gustavo.challenge.domain.model.Agency;
import com.gustavo.challenge.infrastructure.web.dto.request.DistanceRequest;
import com.gustavo.challenge.infrastructure.web.dto.response.DistanceResponse;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class CalculateDistanceUseCase
        implements UseCase<DistanceRequest, Paginator.PageResult<DistanceResponse>> {

    private final AgencyService agencyService;

    @Override
    public Paginator.PageResult<DistanceResponse> execute(DistanceRequest request) {
        return calculateAndPaginate(request);
    }

    private Paginator.PageResult<DistanceResponse> calculateAndPaginate(DistanceRequest req) {
        List<DistanceResponse> sortedDistances = agencyService.getAllAgencies().stream()
                .map(agency -> toDistanceResponse(req.getUserX(), req.getUserY(), agency))
                .sorted(Comparator.comparing(DistanceResponse::getDistance))
                .toList();

        return Paginator.paginate(sortedDistances, req.getPage(), req.getSize());
    }

    private DistanceResponse toDistanceResponse(BigDecimal userX, BigDecimal userY, Agency agency) {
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
