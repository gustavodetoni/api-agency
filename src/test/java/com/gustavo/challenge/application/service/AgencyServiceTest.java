package com.gustavo.challenge.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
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

import com.gustavo.challenge.domain.exception.AlreadyExistsException;
import com.gustavo.challenge.domain.model.Agency;
import com.gustavo.challenge.domain.repository.AgencyRepository;
import com.gustavo.challenge.infrastructure.web.dto.request.AgencyRequest;
import com.gustavo.challenge.infrastructure.web.mapper.AgencyMapper;

@ExtendWith(MockitoExtension.class)
@DisplayName("AgencyService Unit Tests")
class AgencyServiceTest {

    @Mock
    private AgencyRepository agencyRepository;

    @Mock
    private CacheService cacheService;

    @Mock
    private AgencyMapper agencyMapper;

    @InjectMocks
    private AgencyService agencyService;

    private static final String AGENCIES_CACHE_KEY = "agencies:all";
    private AgencyRequest agencyRequest;
    private Agency agency;
    private List<Agency> agencies;

    @BeforeEach
    void setUp() {
        agencyRequest = new AgencyRequest();
        agencyRequest.setName("Agência Teste");
        agencyRequest.setPosX(new BigDecimal("10.123456"));
        agencyRequest.setPosY(new BigDecimal("20.654321"));

        agency = Agency.builder()
            .name("Agência Teste")
            .posX(new BigDecimal("10.123456"))
            .posY(new BigDecimal("20.654321"))
            .build();

        agencies = Arrays.asList(
            Agency.builder()
                .name("Agência 1")
                .posX(new BigDecimal("1.000000"))
                .posY(new BigDecimal("1.000000"))
                .build(),
            Agency.builder()
                .name("Agência 2")
                .posX(new BigDecimal("2.000000"))
                .posY(new BigDecimal("2.000000"))
                .build()
        );
    }

    @Nested
    @DisplayName("Get All Agencies Tests")
    class GetAllAgenciesTests {

        @Test
        @DisplayName("Should return agencies from cache service")
        void shouldReturnAgenciesFromCacheService() {
            when(cacheService.getDataWithRequestControl(
                eq(AGENCIES_CACHE_KEY), 
                any(), 
                eq(Agency.class)
            )).thenReturn(agencies);

            List<Agency> result = agencyService.getAllAgencies();

            assertThat(result).isEqualTo(agencies);
            assertThat(result).hasSize(2);
            verify(cacheService).getDataWithRequestControl(
                eq(AGENCIES_CACHE_KEY), 
                any(), 
                eq(Agency.class)
            );
        }

        @Test
        @DisplayName("Should return empty list when no agencies exist")
        void shouldReturnEmptyListWhenNoAgenciesExist() {
            when(cacheService.getDataWithRequestControl(
                eq(AGENCIES_CACHE_KEY), 
                any(), 
                eq(Agency.class)
            )).thenReturn(Collections.emptyList());

            List<Agency> result = agencyService.getAllAgencies();

            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("Register Agency Tests")
    class RegisterAgencyTests {

        @Test
        @DisplayName("Should register agency successfully")
        void shouldRegisterAgencySuccessfully() {
            when(agencyRepository.existsByName(agencyRequest.getName())).thenReturn(false);
            when(agencyMapper.toEntity(agencyRequest)).thenReturn(agency);
            when(agencyRepository.save(agency)).thenReturn(agency);

            agencyService.registerAgency(agencyRequest);

            verify(agencyRepository).existsByName(agencyRequest.getName());
            verify(agencyMapper).toEntity(agencyRequest);
            verify(agencyRepository).save(agency);
            verify(cacheService).evictCache(AGENCIES_CACHE_KEY);
        }

        @Test
        @DisplayName("Should throw exception when agency name already exists")
        void shouldThrowExceptionWhenAgencyNameAlreadyExists() {
            when(agencyRepository.existsByName(agencyRequest.getName())).thenReturn(true);

            assertThatThrownBy(() -> agencyService.registerAgency(agencyRequest))
                .isInstanceOf(AlreadyExistsException.class)
                .hasMessage("Já existe uma agência com o nome " + agencyRequest.getName());

            verify(agencyRepository).existsByName(agencyRequest.getName());
            verify(agencyMapper, never()).toEntity(any());
            verify(agencyRepository, never()).save(any());
            verify(cacheService, never()).evictCache(any());
        }

        @Test
        @DisplayName("Should handle agency with special characters in name")
        void shouldHandleAgencyWithSpecialCharactersInName() {
            agencyRequest.setName("Agência São José - Centro");
            when(agencyRepository.existsByName(agencyRequest.getName())).thenReturn(false);
            when(agencyMapper.toEntity(agencyRequest)).thenReturn(agency);
            when(agencyRepository.save(agency)).thenReturn(agency);

            agencyService.registerAgency(agencyRequest);

            verify(agencyRepository).existsByName("Agência São José - Centro");
            verify(cacheService).evictCache(AGENCIES_CACHE_KEY);
        }

        @Test
        @DisplayName("Should handle agency with extreme coordinates")
        void shouldHandleAgencyWithExtremeCoordinates() {
            agencyRequest.setPosX(new BigDecimal("999999.999999"));
            agencyRequest.setPosY(new BigDecimal("-999999.999999"));
            
            when(agencyRepository.existsByName(agencyRequest.getName())).thenReturn(false);
            when(agencyMapper.toEntity(agencyRequest)).thenReturn(agency);
            when(agencyRepository.save(agency)).thenReturn(agency);

            agencyService.registerAgency(agencyRequest);

            verify(agencyRepository).save(agency);
            verify(cacheService).evictCache(AGENCIES_CACHE_KEY);
        }
    }

    @Nested
    @DisplayName("Cache Management Tests")
    class CacheManagementTests {

        @Test
        @DisplayName("Should invalidate agencies cache")
        void shouldInvalidateAgenciesCache() {
            agencyService.invalidateAgenciesCache();

            verify(cacheService).evictCache(AGENCIES_CACHE_KEY);
        }

        @Test
        @DisplayName("Should get agencies cache status")
        void shouldGetAgenciesCacheStatus() {
            String expectedStatus = "HIT";
            when(cacheService.getCacheStatus(AGENCIES_CACHE_KEY)).thenReturn(expectedStatus);

            String result = agencyService.getAgenciesCacheStatus();

            assertThat(result).isEqualTo(expectedStatus);
            verify(cacheService).getCacheStatus(AGENCIES_CACHE_KEY);
        }

        @Test
        @DisplayName("Should handle different cache statuses")
        void shouldHandleDifferentCacheStatuses() {
            String[] statuses = {"HIT", "MISS", "EXPIRED", "ERROR"};
            
            for (String status : statuses) {
                when(cacheService.getCacheStatus(AGENCIES_CACHE_KEY)).thenReturn(status);
                
                String result = agencyService.getAgenciesCacheStatus();
                
                assertThat(result).isEqualTo(status);
            }
        }
    }
}