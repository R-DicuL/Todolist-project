package com.km.spring.springboot.todolistproject.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.km.spring.springboot.todolistproject.cache.CacheService;
import com.km.spring.springboot.todolistproject.dto.TaskDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;


@Slf4j
@Service
public class TaskCacheService implements CacheService<String, List<TaskDto>> {

    private final StringRedisTemplate redisTemplate;
    private ObjectMapper objectMapper;
    private static final String TASKS_CHACHE_PREFIX = "tasks:user:";
    private static final Long DEFAULT_TTL_MINUTES = 5L;

    public TaskCacheService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    private String buildKey(Long userId) {
        return TASKS_CHACHE_PREFIX + userId;
    }

    @Override
    public void put(String key, List<TaskDto> tasks, Long timeout, TimeUnit unit) {
        try {
            String json = objectMapper.writeValueAsString(tasks);
            redisTemplate.opsForValue().set(key, json, timeout, unit);
            log.debug("Saved {} tasks to chache with key: {}, TTL: {}{}", tasks.size(),
                    key, timeout, unit);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize tasks to JSON for key: {}", key, e);
        }
    }

    @Override
    public Optional<List<TaskDto>> get(String key) {
        try {
            String json = redisTemplate.opsForValue().get(key);

            if (json == null) {
                log.debug("Cache missed for key: {}", key);
                return Optional.empty();
            }

            List<TaskDto> tasks = objectMapper.readValue(json, new TypeReference<>() {
            });

            log.debug("Cache hit for key: {}, found: {} tasks", key, tasks.size());
            return Optional.of(tasks);

        } catch (JsonProcessingException e) {
            log.error("Failed to parse cached JSON for key: {}", key, e);
            this.remove(key);
            return Optional.empty();
        }
    }

    @Override
    public void remove(String key) {
        redisTemplate.delete(key);
        log.debug("Cache removed for key: {}", key);
    }

    @Override
    public boolean contains(String key) {
        Boolean hasKey = redisTemplate.hasKey(key);
        return Boolean.TRUE.equals(hasKey);
    }

    public void putUserTasks(Long userId, List<TaskDto> tasks) {
        String key = buildKey(userId);
        put(key, tasks, DEFAULT_TTL_MINUTES, TimeUnit.MINUTES);
    }

    public Optional<List<TaskDto>> getUserTasks(Long userId) {
        String key = buildKey(userId);
        return get(key);
    }

    public void removeUserTasks(Long userId) {
        String key = buildKey(userId);
        remove(key);
    }

}
