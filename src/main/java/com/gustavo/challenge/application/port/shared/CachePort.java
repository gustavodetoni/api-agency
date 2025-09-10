package com.gustavo.challenge.application.port.shared;

import java.util.List;
import java.util.function.Supplier;

public interface CachePort {
    <T> List<T> getDataWithRequestControl(String cacheKey, Supplier<List<T>> dataSupplier, Class<T> clazz);

    void evictCache(String cacheKey);

    void evictAllCache();

    String getCacheStatus(String cacheKey);
}