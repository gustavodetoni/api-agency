package com.gustavo.challenge.infrastructure.web.controller;

import java.math.BigDecimal;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.gustavo.challenge.application.service.AgencyService;
import com.gustavo.challenge.application.usecase.CalculateDistanceUseCase;
import com.gustavo.challenge.application.usecase.RegisterAgencyUseCase;
import com.gustavo.challenge.infrastructure.web.dto.request.AgencyRequest;
import com.gustavo.challenge.infrastructure.web.dto.request.DistanceRequest;
import com.gustavo.challenge.infrastructure.web.dto.response.DistanceResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/desafio")
@RequiredArgsConstructor
@Tag(name = "Agências", description = "Operações relacionadas ao gerenciamento de agências bancárias")
public class AgencyController {

    private final AgencyService agencyService;
    private final RegisterAgencyUseCase registerAgencyUseCase;
    private final CalculateDistanceUseCase calculateDistanceUseCase;

    @PostMapping("/cadastrar")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Cadastrar nova agência", description = "Endpoint para cadastro de uma nova agência bancária no sistema. Requer permissão de administrador.")
    public ResponseEntity<String> registerAgency(@RequestBody AgencyRequest request) {
        log.info("Inicio da criação da agência");
        registerAgencyUseCase.execute(request);
        log.info("Agência criada com sucesso");
        return ResponseEntity.ok("Agência cadastrada com sucesso!");
    }

    @GetMapping("/distancia")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @Operation(summary = "Calcular distância até agências", description = "Calcula a distância entre a posição do usuário e todas as agências cadastradas.")
    public ResponseEntity<Page<DistanceResponse>> calculateDistance(
            @RequestParam BigDecimal posX,
            @RequestParam BigDecimal posY,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.info("Inicio da busca de agências");

        String cacheStatus = agencyService.getAgenciesCacheStatus();
        var request = new DistanceRequest(posX, posY, page, size);
        var result = calculateDistanceUseCase.execute(request);

        Page<DistanceResponse> springPage = new PageImpl<>(
                result.content(),
                PageRequest.of(result.page(), result.size()),
                result.totalElements());

        log.info("Busca de agências concluída");

        return ResponseEntity.ok()
                .header("x-cache-status", cacheStatus)
                .body(springPage);
    }
}