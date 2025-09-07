package com.gustavo.challenge.infrastructure.controller;

import com.gustavo.challenge.application.service.CacheService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/cache")
@RequiredArgsConstructor
@Tag(name = "Cache", description = "Operações de gerenciamento do sistema de cache Redis")
public class CacheController {

    private final CacheService cacheService;

    @DeleteMapping("/clear-all")
    @Operation(summary = "Limpar todo o cache", description = "Remove todos os dados armazenados no cache Redis.")
    public ResponseEntity<String> clearAllCache() {
        log.info("Inicio do clear all cache::CacheController");
        cacheService.evictAllCache();
        log.info("Clear all cache concluído::CacheController");
        return ResponseEntity.ok("Todos os caches foram limpos com sucesso!");
    }
}