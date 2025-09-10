package com.gustavo.challenge.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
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

import com.gustavo.challenge.application.port.out.AgencyRepositoryPort;
import com.gustavo.challenge.application.port.shared.CachePort;
import com.gustavo.challenge.domain.model.Agency;
import com.gustavo.challenge.factory.AgencyTestDataFactory;
import com.gustavo.challenge.infrastructure.web.dto.request.DistanceRequest;
import com.gustavo.challenge.infrastructure.web.dto.response.DistancePageResponse;
import com.gustavo.challenge.infrastructure.web.dto.response.DistanceResponse;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes Unitários do CalculateDistanceUseCase")
class CalculateDistanceUseCaseTest {

        @Mock
        private AgencyRepositoryPort agencyRepositoryPort;

        @Mock
        private CachePort cachePort;

        @InjectMocks
        private CalculateDistanceUseCase calculateDistanceUseCase;

        private List<Agency> agencies;
        private static final String AGENCIES_CACHE_KEY = "agencies:all";

        @BeforeEach
        void setUp() {
                agencies = AgencyTestDataFactory.createAgenciesForDistanceTest();
        }

        private DistancePageResponse executeCalculateDistance(BigDecimal userX, BigDecimal userY, int page, int size) {
                var request = new DistanceRequest(userX, userY, page, size);
                return calculateDistanceUseCase.execute(request);
        }

        @Nested
        @DisplayName("Testes de Cálculo de Distância")
        class DistanceCalculationTests {

                @Test
                @DisplayName("Deve calcular distâncias euclidianas corretas")
                void shouldCalculateCorrectEuclideanDistances() {
                        doReturn(agencies).when(cachePort).getDataWithRequestControl(
                                        eq(AGENCIES_CACHE_KEY), any(), eq(Agency.class));
                        when(cachePort.getCacheStatus(AGENCIES_CACHE_KEY)).thenReturn("HIT");

                        BigDecimal userX = new BigDecimal("0.000000");
                        BigDecimal userY = new BigDecimal("0.000000");

                        DistancePageResponse result = executeCalculateDistance(userX, userY, 0, 10);

                        assertThat(result.content()).hasSize(5);

                        DistanceResponse first = result.content().get(0);
                        assertThat(first.getName()).isEqualTo("Agência Centro");
                        assertThat(first.getDistance()).isEqualByComparingTo(new BigDecimal("0.000000"));

                        DistanceResponse second = result.content().get(1);
                        assertThat(second.getName()).isEqualTo("Agência Leste");
                        assertThat(second.getDistance()).isEqualByComparingTo(new BigDecimal("1.414214"));

                        DistanceResponse third = result.content().get(2);
                        assertThat(third.getName()).isEqualTo("Agência Oeste");
                        assertThat(third.getDistance()).isEqualByComparingTo(new BigDecimal("2.500000"));

                        DistanceResponse fourth = result.content().get(3);
                        assertThat(fourth.getName()).isEqualTo("Agência Norte");
                        assertThat(fourth.getDistance()).isEqualByComparingTo(new BigDecimal("5.000000"));

                        DistanceResponse fifth = result.content().get(4);
                        assertThat(fifth.getName()).isEqualTo("Agência Sul");
                        assertThat(fifth.getDistance()).isEqualByComparingTo(new BigDecimal("10.000000"));
                }

                @Test
                @DisplayName("Deve calcular distâncias de posição diferente do usuário")
                void shouldCalculateDistancesFromDifferentUserPosition() {
                        doReturn(agencies).when(cachePort).getDataWithRequestControl(
                                        eq(AGENCIES_CACHE_KEY), any(), eq(Agency.class));
                        when(cachePort.getCacheStatus(AGENCIES_CACHE_KEY)).thenReturn("HIT");

                        BigDecimal userX = new BigDecimal("1.000000");
                        BigDecimal userY = new BigDecimal("1.000000");

                        DistancePageResponse result = executeCalculateDistance(userX, userY, 0, 10);

                        assertThat(result.content()).hasSize(5);
                        assertThat(result.totalElements()).isEqualTo(5);
                }

                @Test
                @DisplayName("Deve lidar com coordenadas negativas corretamente")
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

                        doReturn(negativeAgencies).when(cachePort).getDataWithRequestControl(
                                        eq(AGENCIES_CACHE_KEY), any(), eq(Agency.class));
                        when(cachePort.getCacheStatus(AGENCIES_CACHE_KEY)).thenReturn("HIT");

                        BigDecimal userX = new BigDecimal("0.000000");
                        BigDecimal userY = new BigDecimal("0.000000");

                        DistancePageResponse result = executeCalculateDistance(userX, userY, 0, 10);

                        assertThat(result.content()).hasSize(2);
                        assertThat(result.content().get(0).getDistance())
                                        .isEqualByComparingTo(result.content().get(1).getDistance());
                        assertThat(result.content().get(0).getDistance())
                                        .isEqualByComparingTo(new BigDecimal("5.000000"));
                }

                @Test
                @DisplayName("Deve lidar com precisão decimal corretamente")
                void shouldHandleDecimalPrecisionCorrectly() {
                        List<Agency> precisionAgencies = Arrays.asList(
                                        Agency.builder()
                                                        .name("Agência Precisa")
                                                        .posX(new BigDecimal("1.123456"))
                                                        .posY(new BigDecimal("2.654321"))
                                                        .build());

                        doReturn(precisionAgencies).when(cachePort).getDataWithRequestControl(
                                        eq(AGENCIES_CACHE_KEY), any(), eq(Agency.class));
                        when(cachePort.getCacheStatus(AGENCIES_CACHE_KEY)).thenReturn("HIT");

                        BigDecimal userX = new BigDecimal("0.000000");
                        BigDecimal userY = new BigDecimal("0.000000");

                        DistancePageResponse result = executeCalculateDistance(userX, userY, 0, 10);

                        assertThat(result.content()).hasSize(1);
                        BigDecimal distance = result.content().get(0).getDistance();
                        assertThat(distance.scale()).isEqualTo(6);
                        assertThat(distance).isPositive();
                }
        }

        @Nested
        @DisplayName("Testes de Ordenação")
        class SortingTests {

                @Test
                @DisplayName("Deve ordenar agências por distância crescente")
                void shouldSortAgenciesByDistanceAscending() {
                        doReturn(agencies).when(cachePort).getDataWithRequestControl(
                                        eq(AGENCIES_CACHE_KEY), any(), eq(Agency.class));
                        when(cachePort.getCacheStatus(AGENCIES_CACHE_KEY)).thenReturn("HIT");

                        BigDecimal userX = new BigDecimal("0.000000");
                        BigDecimal userY = new BigDecimal("0.000000");

                        DistancePageResponse result = executeCalculateDistance(userX, userY, 0, 10);

                        List<DistanceResponse> content = result.content();
                        for (int i = 0; i < content.size() - 1; i++) {
                                assertThat(content.get(i).getDistance())
                                                .isLessThanOrEqualTo(content.get(i + 1).getDistance());
                        }
                }

                @Test
                @DisplayName("Deve manter ordenação estável para distâncias iguais")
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

                        doReturn(equalDistanceAgencies).when(cachePort).getDataWithRequestControl(
                                        eq(AGENCIES_CACHE_KEY), any(), eq(Agency.class));
                        when(cachePort.getCacheStatus(AGENCIES_CACHE_KEY)).thenReturn("HIT");

                        BigDecimal userX = new BigDecimal("0.000000");
                        BigDecimal userY = new BigDecimal("0.000000");

                        DistancePageResponse result = executeCalculateDistance(userX, userY, 0, 10);

                        assertThat(result.content()).hasSize(2);
                        assertThat(result.content().get(0).getDistance())
                                        .isEqualByComparingTo(result.content().get(1).getDistance());
                }
        }

        @Nested
        @DisplayName("Testes de Paginação")
        class PaginationTests {

                @Test
                @DisplayName("Deve paginar resultados corretamente")
                void shouldPaginateResultsCorrectly() {
                        doReturn(agencies).when(cachePort).getDataWithRequestControl(
                                        eq(AGENCIES_CACHE_KEY), any(), eq(Agency.class));
                        when(cachePort.getCacheStatus(AGENCIES_CACHE_KEY)).thenReturn("HIT");

                        BigDecimal userX = new BigDecimal("0.000000");
                        BigDecimal userY = new BigDecimal("0.000000");

                        DistancePageResponse firstPage = executeCalculateDistance(userX, userY, 0, 2);
                        DistancePageResponse secondPage = executeCalculateDistance(userX, userY, 1, 2);

                        assertThat(firstPage.content()).hasSize(2);
                        assertThat(secondPage.content()).hasSize(2);
                        assertThat(firstPage.totalElements()).isEqualTo(5);
                        assertThat(firstPage.page()).isEqualTo(0);
                        assertThat(secondPage.page()).isEqualTo(1);
                }

                @Test
                @DisplayName("Deve lidar com página vazia corretamente")
                void shouldHandleEmptyPageCorrectly() {
                        doReturn(agencies).when(cachePort).getDataWithRequestControl(
                                        eq(AGENCIES_CACHE_KEY), any(), eq(Agency.class));
                        when(cachePort.getCacheStatus(AGENCIES_CACHE_KEY)).thenReturn("HIT");

                        BigDecimal userX = new BigDecimal("0.000000");
                        BigDecimal userY = new BigDecimal("0.000000");

                        DistancePageResponse result = executeCalculateDistance(userX, userY, 1, 4);

                        assertThat(result.content()).hasSize(1);
                        assertThat(result.totalElements()).isEqualTo(5);
                }
        }

        @Nested
        @DisplayName("Testes de Casos Extremos")
        class EdgeCasesTests {

                @Test
                @DisplayName("Deve lidar com lista de agências vazia")
                void shouldHandleEmptyAgencyList() {
                        doReturn(Collections.emptyList()).when(cachePort).getDataWithRequestControl(
                                        eq(AGENCIES_CACHE_KEY), any(), eq(Agency.class));
                        when(cachePort.getCacheStatus(AGENCIES_CACHE_KEY)).thenReturn("MISS");

                        BigDecimal userX = new BigDecimal("0.000000");
                        BigDecimal userY = new BigDecimal("0.000000");

                        DistancePageResponse result = executeCalculateDistance(userX, userY, 0, 10);

                        assertThat(result.content()).isEmpty();
                        assertThat(result.totalElements()).isEqualTo(0);
                }

                @Test
                @DisplayName("Deve lidar com coordenadas extremas")
                void shouldHandleExtremeCoordinates() {
                        List<Agency> extremeAgencies = Arrays.asList(
                                        Agency.builder()
                                                        .name("Agência Extrema")
                                                        .posX(new BigDecimal("999999.999999"))
                                                        .posY(new BigDecimal("999999.999999"))
                                                        .build());

                        doReturn(extremeAgencies).when(cachePort).getDataWithRequestControl(
                                        eq(AGENCIES_CACHE_KEY), any(), eq(Agency.class));
                        when(cachePort.getCacheStatus(AGENCIES_CACHE_KEY)).thenReturn("HIT");

                        BigDecimal userX = new BigDecimal("-999999.999999");
                        BigDecimal userY = new BigDecimal("-999999.999999");

                        DistancePageResponse result = executeCalculateDistance(userX, userY, 0, 10);

                        assertThat(result.content()).hasSize(1);
                        assertThat(result.content().get(0).getDistance()).isPositive();
                }

                @Test
                @DisplayName("Deve lidar com coordenadas zero")
                void shouldHandleZeroCoordinates() {
                        List<Agency> zeroAgencies = Arrays.asList(
                                        Agency.builder()
                                                        .name("Agência Zero")
                                                        .posX(BigDecimal.ZERO)
                                                        .posY(BigDecimal.ZERO)
                                                        .build());

                        doReturn(zeroAgencies).when(cachePort).getDataWithRequestControl(
                                        eq(AGENCIES_CACHE_KEY), any(), eq(Agency.class));
                        when(cachePort.getCacheStatus(AGENCIES_CACHE_KEY)).thenReturn("HIT");

                        BigDecimal userX = BigDecimal.ZERO;
                        BigDecimal userY = BigDecimal.ZERO;

                        DistancePageResponse result = executeCalculateDistance(userX, userY, 0, 10);

                        assertThat(result.content()).hasSize(1);
                        assertThat(result.content().get(0).getDistance())
                                        .isEqualByComparingTo(BigDecimal.ZERO);
                }
        }
}