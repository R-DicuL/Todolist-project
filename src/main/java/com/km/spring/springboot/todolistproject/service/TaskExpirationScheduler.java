package com.km.spring.springboot.todolistproject.service;

import com.km.spring.springboot.todolistproject.dto.DeadlineMessageDto;
import com.km.spring.springboot.todolistproject.entity.TaskEntity;
import com.km.spring.springboot.todolistproject.entity.TaskStatus;
import com.km.spring.springboot.todolistproject.repository.TaskRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaskExpirationScheduler {
    private final TaskRepository taskRepository;
    private final RabbitTemplate rabbitTemplate;
    final ObjectMapper objectMapper;
    private final Map<Long, LocalDateTime> lastNotificationCache = new ConcurrentHashMap<>();

    private static final long NOTIFICATION_COOLDOWN_HOURS = 12;
    private static final long NOTIFICATION_THRESHOLD_HOURS = 24;
    private static final long CACHE_CLEANUP_HOURS = 48;

    @Scheduled(fixedRate = 300000)
    @Transactional
    public void updateExpiredTasks() {
        LocalDateTime now = LocalDateTime.now();

        int updateCount = taskRepository.markAllExpiredTasksAsFailed(now);
        if (updateCount > 0) {
            log.info("Task expiration has been marked as failed: {}", updateCount);
        }

        sendOneWarningExpireNotification();
    }

    public void sendOneWarningExpireNotification() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expirationTime = now.plusHours(NOTIFICATION_THRESHOLD_HOURS);

        List<TaskEntity> tasks = taskRepository.findByStatusAndEndDateBetween(
                TaskStatus.ACTIVE,
                now,
                expirationTime);

        log.info("Found {} active tasks with deadline in next {} hours", tasks.size(),
                NOTIFICATION_THRESHOLD_HOURS);

        for (TaskEntity task : tasks) {
            checkAndSendNotification(task, now);
        }

        cleanupCache(now);
    }

    private void checkAndSendNotification(TaskEntity task, LocalDateTime now) {
        Long taskId = task.getId();
        LocalDateTime lastSent = lastNotificationCache.get(taskId);

        boolean shouldSend = (lastSent == null) ||
                (lastSent.plusHours(NOTIFICATION_COOLDOWN_HOURS).isBefore(now));

        if (shouldSend) {
            try {
                DeadlineMessageDto message = new DeadlineMessageDto(
                        task.getUser().getEmail(),
                        task.getTitle(),
                        task.getUser().getUsername()
                );

                String jsonMessage = objectMapper.writeValueAsString(message);
                rabbitTemplate.convertAndSend("deadline.queue", jsonMessage);

                lastNotificationCache.put(taskId, now);
                log.info("Sent deadline message for task {} with deadline: {}." +
                                " Next notification allowed after {}",
                        taskId, task.getEndDate(), now.plusHours(NOTIFICATION_THRESHOLD_HOURS));
            } catch (Exception e) {
                log.error("Failed to send message deadline for task {}: {}", taskId, e.getMessage());
            }
        } else {
            LocalDateTime nextAllowed = lastSent.plusHours(NOTIFICATION_COOLDOWN_HOURS);
            log.debug("Skip task {} - last message at {}, next allowed at {}",
                    taskId, lastSent, nextAllowed);
        }
    }


    private void cleanupCache(LocalDateTime now) {
        LocalDateTime threshold = now.minusHours(CACHE_CLEANUP_HOURS);
        int beforeSize = lastNotificationCache.size();

        lastNotificationCache.entrySet().removeIf(entry ->
                entry.getValue().isBefore(threshold));

        int afterSize = lastNotificationCache.size();

        if (beforeSize != afterSize) {
            log.info("Cache cleanup: removed {} old entries, {} remaining:",
                    beforeSize - afterSize, afterSize);
        }
    }

}