package com.gustavo.challenge.infrastructure.adapter.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gustavo.challenge.application.port.shared.CachePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

@Service
@RequiredArgsConstructor
@Slf4j
public class RedisAdapter implements CachePort {

    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;

    @Value("${cache.max-requests:10}")
    private int maxRequests;

    @Value("${cache.ttl-minutes:5}")
    private int ttlMinutes;

    private static final String COUNTER_SUFFIX = ":counter";
    private static final String DATA_SUFFIX = ":data";

    @Override
    public <T> List<T> getDataWithRequestControl(String cacheKey, Supplier<List<T>> dataSupplier, Class<T> clazz) {
        CacheKey key = new CacheKey(cacheKey);

        try {
            Object cachedData = redisTemplate.opsForValue().get(key.data());
            Integer currentCount = objectMapper.convertValue(
                    redisTemplate.opsForValue().get(key.counter()), Integer.class);

            if (cachedData != null && currentCount != null && currentCount < maxRequests) {
                redisTemplate.opsForValue().increment(key.counter());
                log.debug("Cache hit [{}] - requisição em cache {}/{}", cacheKey, currentCount + 1, maxRequests);

                return objectMapper.convertValue(cachedData,
                        objectMapper.getTypeFactory().constructCollectionType(List.class, clazz));
            }

            log.info("Cache miss [{}] - carregando do banco", cacheKey);
            List<T> freshData = dataSupplier.get();

            redisTemplate.opsForValue().set(key.data(), freshData, ttlMinutes, TimeUnit.MINUTES);
            redisTemplate.opsForValue().set(key.counter(), 1, ttlMinutes, TimeUnit.MINUTES);

            log.info("Cache atualizado [{}] - {} registros carregados", cacheKey, freshData.size());
            return freshData;
        } catch (Exception error) {
            log.error("Erro no cache [{}]: {}", cacheKey, error.getMessage());
            return dataSupplier.get();
        }
    }

    @Override
    public void evictCache(String cacheKey) {
        CacheKey key = new CacheKey(cacheKey);
        redisTemplate.delete(key.data());
        redisTemplate.delete(key.counter());
    }

    @Override
    public void evictAllCache() {
        redisTemplate.getConnectionFactory().getConnection().serverCommands().flushAll();
    }

    @Override
    public String getCacheStatus(String cacheKey) {
        CacheKey key = new CacheKey(cacheKey);
        try {
            Object cachedData = redisTemplate.opsForValue().get(key.data());
            Integer currentCount = objectMapper.convertValue(
                    redisTemplate.opsForValue().get(key.counter()), Integer.class);

            if (cachedData != null && currentCount != null && currentCount < maxRequests) {
                return "hit";
            }

            return "miss";
        } catch (Exception error) {
            log.error("Erro ao verificar status do cache [{}]: {}", cacheKey, error.getMessage());
            return "miss";
        }
    }

    private record CacheKey(String base) {
        String data() {
            return base + DATA_SUFFIX;
        }

        String counter() {
            return base + COUNTER_SUFFIX;
        }
    }
}