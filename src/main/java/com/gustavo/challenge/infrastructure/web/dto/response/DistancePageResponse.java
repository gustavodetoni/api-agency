package com.gustavo.challenge.infrastructure.web.dto.response;

import java.util.List;

public record DistancePageResponse(
        List<DistanceResponse> content,
        int page,
        int size,
        long totalElements,
        String cacheStatus
) {
}