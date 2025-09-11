package com.gustavo.challenge.application.usecase;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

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
import com.gustavo.challenge.domain.exception.AlreadyExistsException;
import com.gustavo.challenge.domain.model.Agency;
import com.gustavo.challenge.factory.AgencyTestDataFactory;
import com.gustavo.challenge.infrastructure.web.dto.request.AgencyRequest;
import com.gustavo.challenge.infrastructure.web.dto.response.AgencyResponse;
import com.gustavo.challenge.infrastructure.web.mapper.AgencyMapper;

@ExtendWith(MockitoExtension.class)
@DisplayName("RegisterAgencyUseCase Unit Tests")
class RegisterAgencyUseCaseTest {

        @Mock
        private AgencyRepositoryPort agencyRepositoryPort;

        @Mock
        private CachePort cachePort;

        @Mock
        private AgencyMapper agencyMapper;

        @InjectMocks
        private RegisterAgencyUseCase registerAgencyUseCase;

        private AgencyRequest agencyRequest;
        private Agency agency;
        private AgencyResponse agencyResponse;
        private static final String AGENCIES_CACHE_KEY = "agencies:all";

        @BeforeEach
        void setUp() {
                agencyRequest = AgencyTestDataFactory.createValidAgencyRequest();
                
                agency = AgencyTestDataFactory.createValidAgency();
                
                agencyResponse = AgencyResponse.builder()
                        .name("Agência Teste")
                        .posX(new BigDecimal("10.123456"))
                        .posY(new BigDecimal("20.654321"))
                        .build();
        }

        @Nested
        @DisplayName("Execute Tests")
        class ExecuteTests {

                @Test
                @DisplayName("Should execute agency registration successfully")
                void shouldExecuteAgencyRegistrationSuccessfully() {
                        when(agencyRepositoryPort.existsByName(agencyRequest.getName())).thenReturn(false);
                        when(agencyMapper.toEntity(agencyRequest)).thenReturn(agency);
                        when(agencyRepositoryPort.save(agency)).thenReturn(agency);
                        when(agencyMapper.toResponse(agency)).thenReturn(agencyResponse);

                        AgencyResponse result = registerAgencyUseCase.execute(agencyRequest);

                        verify(agencyRepositoryPort).existsByName(agencyRequest.getName());
                        verify(agencyMapper).toEntity(agencyRequest);
                        verify(agencyRepositoryPort).save(agency);
                        verify(cachePort).invalidCache(AGENCIES_CACHE_KEY);
                        verify(agencyMapper).toResponse(agency);
                        assertThat(result).isEqualTo(agencyResponse);
                }

                @Test
                @DisplayName("Should throw AlreadyExistsException when agency name already exists")
                void shouldThrowAlreadyExistsExceptionWhenAgencyNameAlreadyExists() {
                        when(agencyRepositoryPort.existsByName(agencyRequest.getName())).thenReturn(true);

                        assertThatThrownBy(() -> registerAgencyUseCase.execute(agencyRequest))
                                        .isInstanceOf(AlreadyExistsException.class)
                                        .hasMessage("Já existe uma agência com o nome " + agencyRequest.getName());

                        verify(agencyRepositoryPort).existsByName(agencyRequest.getName());
                }

                @Test
                @DisplayName("Should handle agency with minimum coordinates")
                void shouldHandleAgencyWithMinimumCoordinates() {
                        agencyRequest.setPosX(new BigDecimal("-999999.999999"));
                        agencyRequest.setPosY(new BigDecimal("-999999.999999"));

                        Agency updatedAgency = Agency.builder()
                                        .name("Agência Teste")
                                        .posX(new BigDecimal("-999999.999999"))
                                        .posY(new BigDecimal("-999999.999999"))
                                        .build();

                        AgencyResponse updatedResponse = AgencyResponse.builder()
                                        .name("Agência Teste")
                                        .posX(new BigDecimal("-999999.999999"))
                                        .posY(new BigDecimal("-999999.999999"))
                                        .build();

                        when(agencyRepositoryPort.existsByName(agencyRequest.getName())).thenReturn(false);
                        when(agencyMapper.toEntity(agencyRequest)).thenReturn(updatedAgency);
                        when(agencyRepositoryPort.save(updatedAgency)).thenReturn(updatedAgency);
                        when(agencyMapper.toResponse(updatedAgency)).thenReturn(updatedResponse);

                        AgencyResponse result = registerAgencyUseCase.execute(agencyRequest);

                        verify(agencyRepositoryPort).existsByName(agencyRequest.getName());
                        verify(agencyMapper).toEntity(agencyRequest);
                        verify(agencyRepositoryPort).save(updatedAgency);
                        verify(cachePort).invalidCache(AGENCIES_CACHE_KEY);
                        verify(agencyMapper).toResponse(updatedAgency);
                        assertThat(result).isEqualTo(updatedResponse);
                }

                @Test
                @DisplayName("Should handle agency with maximum coordinates")
                void shouldHandleAgencyWithMaximumCoordinates() {
                        agencyRequest.setPosX(new BigDecimal("999999.999999"));
                        agencyRequest.setPosY(new BigDecimal("999999.999999"));

                        Agency updatedAgency = Agency.builder()
                                        .name("Agência Teste")
                                        .posX(new BigDecimal("999999.999999"))
                                        .posY(new BigDecimal("999999.999999"))
                                        .build();

                        AgencyResponse updatedResponse = AgencyResponse.builder()
                                        .name("Agência Teste")
                                        .posX(new BigDecimal("999999.999999"))
                                        .posY(new BigDecimal("999999.999999"))
                                        .build();

                        when(agencyRepositoryPort.existsByName(agencyRequest.getName())).thenReturn(false);
                        when(agencyMapper.toEntity(agencyRequest)).thenReturn(updatedAgency);
                        when(agencyRepositoryPort.save(updatedAgency)).thenReturn(updatedAgency);
                        when(agencyMapper.toResponse(updatedAgency)).thenReturn(updatedResponse);

                        AgencyResponse result = registerAgencyUseCase.execute(agencyRequest);

                        verify(agencyRepositoryPort).existsByName(agencyRequest.getName());
                        verify(agencyMapper).toEntity(agencyRequest);
                        verify(agencyRepositoryPort).save(updatedAgency);
                        verify(cachePort).invalidCache(AGENCIES_CACHE_KEY);
                        verify(agencyMapper).toResponse(updatedAgency);
                        assertThat(result).isEqualTo(updatedResponse);
                }

                @Test
                @DisplayName("Should handle agency with zero coordinates")
                void shouldHandleAgencyWithZeroCoordinates() {
                        agencyRequest.setPosX(BigDecimal.ZERO);
                        agencyRequest.setPosY(BigDecimal.ZERO);

                        Agency updatedAgency = Agency.builder()
                                        .name("Agência Teste")
                                        .posX(BigDecimal.ZERO)
                                        .posY(BigDecimal.ZERO)
                                        .build();

                        AgencyResponse updatedResponse = AgencyResponse.builder()
                                        .name("Agência Teste")
                                        .posX(BigDecimal.ZERO)
                                        .posY(BigDecimal.ZERO)
                                        .build();

                        when(agencyRepositoryPort.existsByName(agencyRequest.getName())).thenReturn(false);
                        when(agencyMapper.toEntity(agencyRequest)).thenReturn(updatedAgency);
                        when(agencyRepositoryPort.save(updatedAgency)).thenReturn(updatedAgency);
                        when(agencyMapper.toResponse(updatedAgency)).thenReturn(updatedResponse);

                        AgencyResponse result = registerAgencyUseCase.execute(agencyRequest);

                        verify(agencyRepositoryPort).existsByName(agencyRequest.getName());
                        verify(agencyMapper).toEntity(agencyRequest);
                        verify(agencyRepositoryPort).save(updatedAgency);
                        verify(cachePort).invalidCache(AGENCIES_CACHE_KEY);
                        verify(agencyMapper).toResponse(updatedAgency);
                        assertThat(result).isEqualTo(updatedResponse);
                }
        }
}