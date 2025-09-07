package com.gustavo.challenge.infrastructure.controller;

import com.gustavo.challenge.application.service.CacheService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cache")
@RequiredArgsConstructor
@Slf4j
public class CacheController {

    private final CacheService cacheService;

    @DeleteMapping("/clear-all")
    public ResponseEntity<String> clearAllCache() {
        log.info("Inicio do clear all cache::CacheController");
        cacheService.evictAllCache();
        log.info("Clear all cache concluído::CacheController");
        return ResponseEntity.ok("Todos os caches foram limpos com sucesso!");
    }
}