package com.gustavo.challenge.application.port.shared;

import java.util.List;
import java.util.function.Supplier;

public interface CachePort {
    <T> List<T> findAllWithCache(String cacheKey, Supplier<List<T>> dataSupplier, Class<T> clazz);

    void invalidCache(String cacheKey);

    void invalidAllCache();

    String getCacheStatus(String cacheKey);
}