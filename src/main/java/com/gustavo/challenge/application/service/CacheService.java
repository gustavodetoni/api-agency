package com.gustavo.challenge.application.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

@Service
@RequiredArgsConstructor
@Slf4j
public class CacheService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;
    private static final int MAX_REQUESTS = 10;
    private static final int TTL_MINUTES = 5;
    private static final String COUNTER_SUFFIX = ":counter";
    private static final String DATA_SUFFIX = ":data";

    public <T> List<T> getDataWithRequestControl(String cacheKey, Supplier<List<T>> dataSupplier, Class<T> clazz) {
        String dataKey = cacheKey + DATA_SUFFIX;
        String counterKey = cacheKey + COUNTER_SUFFIX;

        try {
            Object cachedData = redisTemplate.opsForValue().get(dataKey);
            Integer currentCount = (Integer) redisTemplate.opsForValue().get(counterKey);

            if (cachedData != null && currentCount != null && currentCount < MAX_REQUESTS) {
                redisTemplate.opsForValue().increment(counterKey);
                log.debug("Cache hit para chave: {}, requisição: {}/{}", cacheKey, currentCount + 1,
                        MAX_REQUESTS + "::CacheService");

                List<T> result = objectMapper.convertValue(cachedData,
                        objectMapper.getTypeFactory().constructCollectionType(List.class, clazz));
                return result;
            }

            log.info("Cache miss para chave: {}, buscando dados do banco", cacheKey + "::CacheService");
            List<T> freshData = dataSupplier.get();

            redisTemplate.opsForValue().set(dataKey, freshData, TTL_MINUTES, TimeUnit.MINUTES);
            redisTemplate.opsForValue().set(counterKey, 1, TTL_MINUTES, TimeUnit.MINUTES);

            log.info("Dados cacheados com sucesso para chave: {}", cacheKey + "::CacheService");
            return freshData;

        } catch (Exception error) {
            log.error("Erro no cache para chave: {}, buscando dados do banco", cacheKey + "::CacheService", error);
            return dataSupplier.get();
        }
    }

    public void evictCache(String cacheKey) {
        String dataKey = cacheKey + DATA_SUFFIX;
        String counterKey = cacheKey + COUNTER_SUFFIX;

        redisTemplate.delete(dataKey);
        redisTemplate.delete(counterKey);

        log.info("Cache invalidado para chave: {}", cacheKey + "::CacheService");
    }

    public void evictAllCache() {
        redisTemplate.getConnectionFactory().getConnection().serverCommands().flushAll();
        log.info("Todos os caches foram invalidados::CacheService");
    }

    public String getCacheStatus(String cacheKey) {
        String dataKey = cacheKey + DATA_SUFFIX;
        String counterKey = cacheKey + COUNTER_SUFFIX;

        try {
            boolean dataExists = Boolean.TRUE.equals(redisTemplate.hasKey(dataKey));
            Integer counter = (Integer) redisTemplate.opsForValue().get(counterKey);

            if (!dataExists) {
                return "miss";
            }

            int currentCounter = counter != null ? counter : 0;

            if (currentCounter < MAX_REQUESTS) {
                return "hit";
            }

            return "miss";
        } catch (Exception error) {
            log.error("Erro ao obter status do cache para chave: {}", cacheKey + "::CacheService", error);
            return "MISS";
        }
    }
}