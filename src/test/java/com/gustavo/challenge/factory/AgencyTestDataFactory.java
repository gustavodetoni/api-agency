package com.gustavo.challenge.factory;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import com.gustavo.challenge.domain.model.Agency;
import com.gustavo.challenge.infrastructure.web.dto.request.AgencyRequest;

public class AgencyTestDataFactory {

    public static AgencyRequest createValidAgencyRequest() {
        AgencyRequest request = new AgencyRequest();
        request.setName("Agência Teste");
        request.setPosX(new BigDecimal("10.123456"));
        request.setPosY(new BigDecimal("20.654321"));
        return request;
    }

    public static AgencyRequest createAgencyRequestWithName(String name) {
        AgencyRequest request = new AgencyRequest();
        request.setName(name);
        request.setPosX(new BigDecimal("10.123456"));
        request.setPosY(new BigDecimal("20.654321"));
        return request;
    }

    public static AgencyRequest createAgencyRequestWithCoordinates(BigDecimal posX, BigDecimal posY) {
        AgencyRequest request = new AgencyRequest();
        request.setName("Agência Teste");
        request.setPosX(posX);
        request.setPosY(posY);
        return request;
    }

    public static Agency createValidAgency() {
        return Agency.builder()
            .id(UUID.randomUUID())
            .name("Agência Teste")
            .posX(new BigDecimal("10.123456"))
            .posY(new BigDecimal("20.654321"))
            .createdAt(ZonedDateTime.now())
            .updatedAt(ZonedDateTime.now())
            .build();
    }

    public static Agency createAgencyWithCoordinates(String name, BigDecimal posX, BigDecimal posY) {
        return Agency.builder()
            .id(UUID.randomUUID())
            .name(name)
            .posX(posX)
            .posY(posY)
            .createdAt(ZonedDateTime.now())
            .updatedAt(ZonedDateTime.now())
            .build();
    }

    public static List<Agency> createAgenciesForDistanceTest() {
        return Arrays.asList(
            createAgencyWithCoordinates("Agência Centro", BigDecimal.ZERO, BigDecimal.ZERO),
            createAgencyWithCoordinates("Agência Norte", new BigDecimal("3.000000"), new BigDecimal("4.000000")),
            createAgencyWithCoordinates("Agência Sul", new BigDecimal("6.000000"), new BigDecimal("8.000000")),
            createAgencyWithCoordinates("Agência Leste", new BigDecimal("1.000000"), new BigDecimal("1.000000")),
            createAgencyWithCoordinates("Agência Oeste", new BigDecimal("-2.000000"), new BigDecimal("-1.500000"))
        );
    }

    public static List<Agency> createAgenciesWithEqualDistances() {
        return Arrays.asList(
            createAgencyWithCoordinates("Agência A", new BigDecimal("3.000000"), new BigDecimal("4.000000")),
            createAgencyWithCoordinates("Agência B", new BigDecimal("-3.000000"), new BigDecimal("-4.000000")),
            createAgencyWithCoordinates("Agência C", new BigDecimal("4.000000"), new BigDecimal("3.000000")),
            createAgencyWithCoordinates("Agência D", new BigDecimal("-4.000000"), new BigDecimal("-3.000000"))
        );
    }

    public static List<Agency> createAgenciesWithExtremeCoordinates() {
        return Arrays.asList(
            createAgencyWithCoordinates("Agência Extrema Positiva", 
                new BigDecimal("999999.999999"), new BigDecimal("999999.999999")),
            createAgencyWithCoordinates("Agência Extrema Negativa", 
                new BigDecimal("-999999.999999"), new BigDecimal("-999999.999999")),
            createAgencyWithCoordinates("Agência Mista", 
                new BigDecimal("999999.999999"), new BigDecimal("-999999.999999"))
        );
    }
}