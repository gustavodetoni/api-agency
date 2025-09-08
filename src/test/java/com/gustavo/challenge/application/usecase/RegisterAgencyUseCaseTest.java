package com.gustavo.challenge.application.usecase;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.doThrow;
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

import com.gustavo.challenge.application.service.AgencyService;
import com.gustavo.challenge.domain.exception.AlreadyExistsException;
import com.gustavo.challenge.infrastructure.dto.AgencyRequest;

@ExtendWith(MockitoExtension.class)
@DisplayName("RegisterAgencyUseCase Unit Tests")
class RegisterAgencyUseCaseTest {

    @Mock
    private AgencyService agencyService;

    @InjectMocks
    private RegisterAgencyUseCase registerAgencyUseCase;

    private AgencyRequest agencyRequest;

    @BeforeEach
    void setUp() {
        agencyRequest = new AgencyRequest();
        agencyRequest.setName("Agência Teste");
        agencyRequest.setPosX(new BigDecimal("10.123456"));
        agencyRequest.setPosY(new BigDecimal("20.654321"));
    }

    @Nested
    @DisplayName("Execute Tests")
    class ExecuteTests {

        @Test
        @DisplayName("Should execute agency registration successfully")
        void shouldExecuteAgencyRegistrationSuccessfully() {
            registerAgencyUseCase.execute(agencyRequest);

            verify(agencyService).registerAgency(agencyRequest);
        }

        @Test
        @DisplayName("Should propagate AlreadyExistsException from service")
        void shouldPropagateAlreadyExistsExceptionFromService() {
            doThrow(new AlreadyExistsException("Já existe uma agência com o nome " + agencyRequest.getName()))
                .when(agencyService).registerAgency(agencyRequest);

            assertThatThrownBy(() -> registerAgencyUseCase.execute(agencyRequest))
                .isInstanceOf(AlreadyExistsException.class)
                .hasMessage("Já existe uma agência com o nome " + agencyRequest.getName());

            verify(agencyService).registerAgency(agencyRequest);
        }

        @Test
        @DisplayName("Should handle agency with minimum coordinates")
        void shouldHandleAgencyWithMinimumCoordinates() {
            agencyRequest.setPosX(new BigDecimal("-999999.999999"));
            agencyRequest.setPosY(new BigDecimal("-999999.999999"));

            registerAgencyUseCase.execute(agencyRequest);

            verify(agencyService).registerAgency(agencyRequest);
        }

        @Test
        @DisplayName("Should handle agency with maximum coordinates")
        void shouldHandleAgencyWithMaximumCoordinates() {
            agencyRequest.setPosX(new BigDecimal("999999.999999"));
            agencyRequest.setPosY(new BigDecimal("999999.999999"));

            registerAgencyUseCase.execute(agencyRequest);

            verify(agencyService).registerAgency(agencyRequest);
        }

        @Test
        @DisplayName("Should handle agency with zero coordinates")
        void shouldHandleAgencyWithZeroCoordinates() {
            agencyRequest.setPosX(BigDecimal.ZERO);
            agencyRequest.setPosY(BigDecimal.ZERO);

            registerAgencyUseCase.execute(agencyRequest);

            verify(agencyService).registerAgency(agencyRequest);
        }
    }
}