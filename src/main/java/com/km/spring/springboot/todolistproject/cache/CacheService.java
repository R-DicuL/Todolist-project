package com.km.spring.springboot.todolistproject.cache;

import java.util.Optional;
import java.util.concurrent.TimeUnit;

public interface CacheService<K, V> {

    void put(K key, V value, Long timeout, TimeUnit unit);

    Optional<V> get(K key);

    void remove(K key);

    boolean contains(K key);
}
