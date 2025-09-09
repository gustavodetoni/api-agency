package com.gustavo.challenge.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import com.gustavo.challenge.application.service.AgencyService;
import com.gustavo.challenge.application.shared.Paginator;
import com.gustavo.challenge.domain.model.Agency;
import com.gustavo.challenge.infrastructure.web.dto.request.DistanceRequest;
import com.gustavo.challenge.infrastructure.web.dto.response.DistanceResponse;

@ExtendWith(MockitoExtension.class)
@DisplayName("CalculateDistanceUseCase Unit Tests")
class CalculateDistanceUseCaseTest {

    @Mock
    private AgencyService agencyService;

    @InjectMocks
    private CalculateDistanceUseCase calculateDistanceUseCase;

    private List<Agency> agencies;

    @BeforeEach
    void setUp() {
        agencies = Arrays.asList(
                Agency.builder()
                        .name("Agência Centro")
                        .posX(new BigDecimal("0.000000"))
                        .posY(new BigDecimal("0.000000"))
                        .build(),
                Agency.builder()
                        .name("Agência Norte")
                        .posX(new BigDecimal("3.000000"))
                        .posY(new BigDecimal("4.000000"))
                        .build(),
                Agency.builder()
                        .name("Agência Sul")
                        .posX(new BigDecimal("6.000000"))
                        .posY(new BigDecimal("8.000000"))
                        .build(),
                Agency.builder()
                        .name("Agência Leste")
                        .posX(new BigDecimal("1.000000"))
                        .posY(new BigDecimal("1.000000"))
                        .build());
    }

    private Page<DistanceResponse> executeCalculateDistance(BigDecimal userX, BigDecimal userY, int page, int size) {
        var request = new DistanceRequest(userX, userY, page, size);
        Paginator.PageResult<DistanceResponse> resultPage = calculateDistanceUseCase.execute(request);
        return new PageImpl<>(
                resultPage.content(),
                PageRequest.of(resultPage.page(), resultPage.size()),
                resultPage.totalElements());
    }

    @Nested
    @DisplayName("Distance Calculation Tests")
    class DistanceCalculationTests {

        @Test
        @DisplayName("Should calculate correct euclidean distances")
        void shouldCalculateCorrectEuclideanDistances() {
            when(agencyService.getAllAgencies()).thenReturn(agencies);
            BigDecimal userX = new BigDecimal("0.000000");
            BigDecimal userY = new BigDecimal("0.000000");

            Page<DistanceResponse> result = executeCalculateDistance(userX, userY, 0, 10);

            assertThat(result.getContent()).hasSize(4);

            DistanceResponse first = result.getContent().get(0);
            assertThat(first.getName()).isEqualTo("Agência Centro");
            assertThat(first.getDistance()).isEqualByComparingTo(new BigDecimal("0.000000"));

            DistanceResponse second = result.getContent().get(1);
            assertThat(second.getName()).isEqualTo("Agência Leste");
            assertThat(second.getDistance()).isEqualByComparingTo(new BigDecimal("1.414214"));

            DistanceResponse third = result.getContent().get(2);
            assertThat(third.getName()).isEqualTo("Agência Norte");
            assertThat(third.getDistance()).isEqualByComparingTo(new BigDecimal("5.000000"));

            DistanceResponse fourth = result.getContent().get(3);
            assertThat(fourth.getName()).isEqualTo("Agência Sul");
            assertThat(fourth.getDistance()).isEqualByComparingTo(new BigDecimal("10.000000"));
        }

        @Test
        @DisplayName("Should calculate distances from different user position")
        void shouldCalculateDistancesFromDifferentUserPosition() {
            when(agencyService.getAllAgencies()).thenReturn(agencies);
            BigDecimal userX = new BigDecimal("1.000000");
            BigDecimal userY = new BigDecimal("1.000000");

            Page<DistanceResponse> result = executeCalculateDistance(userX, userY, 0, 10);

            assertThat(result.getContent()).hasSize(4);

            DistanceResponse first = result.getContent().get(0);
            assertThat(first.getName()).isEqualTo("Agência Leste");
            assertThat(first.getDistance()).isEqualByComparingTo(new BigDecimal("0.000000"));
        }

        @Test
        @DisplayName("Should handle negative coordinates correctly")
        void shouldHandleNegativeCoordinatesCorrectly() {
            List<Agency> negativeAgencies = Arrays.asList(
                    Agency.builder()
                            .name("Agência Negativa")
                            .posX(new BigDecimal("-3.000000"))
                            .posY(new BigDecimal("-4.000000"))
                            .build(),
                    Agency.builder()
                            .name("Agência Positiva")
                            .posX(new BigDecimal("3.000000"))
                            .posY(new BigDecimal("4.000000"))
                            .build());

            when(agencyService.getAllAgencies()).thenReturn(negativeAgencies);
            BigDecimal userX = new BigDecimal("0.000000");
            BigDecimal userY = new BigDecimal("0.000000");

            Page<DistanceResponse> result = executeCalculateDistance(userX, userY, 0, 10);

            assertThat(result.getContent()).hasSize(2);
            assertThat(result.getContent().get(0).getDistance())
                    .isEqualByComparingTo(result.getContent().get(1).getDistance());
            assertThat(result.getContent().get(0).getDistance())
                    .isEqualByComparingTo(new BigDecimal("5.000000"));
        }

        @Test
        @DisplayName("Should handle decimal precision correctly")
        void shouldHandleDecimalPrecisionCorrectly() {
            List<Agency> precisionAgencies = Arrays.asList(
                    Agency.builder()
                            .name("Agência Precisa")
                            .posX(new BigDecimal("1.123456"))
                            .posY(new BigDecimal("2.654321"))
                            .build());

            when(agencyService.getAllAgencies()).thenReturn(precisionAgencies);
            BigDecimal userX = new BigDecimal("0.000000");
            BigDecimal userY = new BigDecimal("0.000000");

            Page<DistanceResponse> result = executeCalculateDistance(userX, userY, 0, 10);

            assertThat(result.getContent()).hasSize(1);
            BigDecimal distance = result.getContent().get(0).getDistance();
            assertThat(distance.scale()).isEqualTo(6);
            assertThat(distance).isPositive();
        }
    }

    @Nested
    @DisplayName("Sorting Tests")
    class SortingTests {

        @Test
        @DisplayName("Should sort agencies by distance ascending")
        void shouldSortAgenciesByDistanceAscending() {
            when(agencyService.getAllAgencies()).thenReturn(agencies);
            BigDecimal userX = new BigDecimal("0.000000");
            BigDecimal userY = new BigDecimal("0.000000");

            Page<DistanceResponse> result = executeCalculateDistance(userX, userY, 0, 10);

            List<DistanceResponse> content = result.getContent();
            for (int i = 0; i < content.size() - 1; i++) {
                assertThat(content.get(i).getDistance())
                        .isLessThanOrEqualTo(content.get(i + 1).getDistance());
            }
        }

        @Test
        @DisplayName("Should maintain stable sort for equal distances")
        void shouldMaintainStableSortForEqualDistances() {
            List<Agency> equalDistanceAgencies = Arrays.asList(
                    Agency.builder()
                            .name("Agência A")
                            .posX(new BigDecimal("3.000000"))
                            .posY(new BigDecimal("4.000000"))
                            .build(),
                    Agency.builder()
                            .name("Agência B")
                            .posX(new BigDecimal("-3.000000"))
                            .posY(new BigDecimal("-4.000000"))
                            .build());

            when(agencyService.getAllAgencies()).thenReturn(equalDistanceAgencies);
            BigDecimal userX = new BigDecimal("0.000000");
            BigDecimal userY = new BigDecimal("0.000000");

            Page<DistanceResponse> result = executeCalculateDistance(userX, userY, 0, 10);

            assertThat(result.getContent()).hasSize(2);
            assertThat(result.getContent().get(0).getDistance())
                    .isEqualByComparingTo(result.getContent().get(1).getDistance());
        }
    }

    @Nested
    @DisplayName("Pagination Tests")
    class PaginationTests {

        @Test
        @DisplayName("Should paginate results correctly")
        void shouldPaginateResultsCorrectly() {
            when(agencyService.getAllAgencies()).thenReturn(agencies);
            BigDecimal userX = new BigDecimal("0.000000");
            BigDecimal userY = new BigDecimal("0.000000");

            Page<DistanceResponse> firstPage = executeCalculateDistance(userX, userY, 0, 2);

            Page<DistanceResponse> secondPage = executeCalculateDistance(userX, userY, 1, 2);

            assertThat(firstPage.getContent()).hasSize(2);
            assertThat(secondPage.getContent()).hasSize(2);
            assertThat(firstPage.getTotalElements()).isEqualTo(4);
            assertThat(firstPage.getTotalPages()).isEqualTo(2);
            assertThat(firstPage.isFirst()).isTrue();
            assertThat(secondPage.isLast()).isTrue();
        }

        @Test
        @DisplayName("Should handle empty page correctly")
        void shouldHandleEmptyPageCorrectly() {
            when(agencyService.getAllAgencies()).thenReturn(agencies);
            BigDecimal userX = new BigDecimal("0.000000");
            BigDecimal userY = new BigDecimal("0.000000");

            Page<DistanceResponse> result = executeCalculateDistance(userX, userY, 10, 2);

            assertThat(result.getContent()).isEmpty();
            assertThat(result.getTotalElements()).isEqualTo(4);
        }
    }

    @Nested
    @DisplayName("Edge Cases Tests")
    class EdgeCasesTests {

        @Test
        @DisplayName("Should handle empty agency list")
        void shouldHandleEmptyAgencyList() {
            when(agencyService.getAllAgencies()).thenReturn(Collections.emptyList());
            BigDecimal userX = new BigDecimal("0.000000");
            BigDecimal userY = new BigDecimal("0.000000");

            Page<DistanceResponse> result = executeCalculateDistance(userX, userY, 0, 10);

            assertThat(result.getContent()).isEmpty();
            assertThat(result.getTotalElements()).isEqualTo(0);
        }

        @Test
        @DisplayName("Should handle extreme coordinates")
        void shouldHandleExtremeCoordinates() {
            List<Agency> extremeAgencies = Arrays.asList(
                    Agency.builder()
                            .name("Agência Extrema")
                            .posX(new BigDecimal("999999.999999"))
                            .posY(new BigDecimal("999999.999999"))
                            .build());

            when(agencyService.getAllAgencies()).thenReturn(extremeAgencies);
            BigDecimal userX = new BigDecimal("-999999.999999");
            BigDecimal userY = new BigDecimal("-999999.999999");

            Page<DistanceResponse> result = executeCalculateDistance(userX, userY, 0, 10);

            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().get(0).getDistance()).isPositive();
        }

        @Test
        @DisplayName("Should handle zero coordinates")
        void shouldHandleZeroCoordinates() {
            List<Agency> zeroAgencies = Arrays.asList(
                    Agency.builder()
                            .name("Agência Zero")
                            .posX(BigDecimal.ZERO)
                            .posY(BigDecimal.ZERO)
                            .build());

            when(agencyService.getAllAgencies()).thenReturn(zeroAgencies);
            BigDecimal userX = BigDecimal.ZERO;
            BigDecimal userY = BigDecimal.ZERO;

            Page<DistanceResponse> result = executeCalculateDistance(userX, userY, 0, 10);

            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().get(0).getDistance())
                    .isEqualByComparingTo(BigDecimal.ZERO);
        }
    }
}