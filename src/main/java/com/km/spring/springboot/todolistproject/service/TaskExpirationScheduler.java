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
        LocalDateTime expirationTime = now.plusDays(1);

        List<TaskEntity> tasks = taskRepository.findByStatusAndEndDateBetween(
                TaskStatus.ACTIVE,
                now,
                expirationTime);

        for (TaskEntity task : tasks) {
            Long taskId = task.getId();
            LocalDateTime lastSent = lastNotificationCache.get(taskId);

            if (lastSent == null || lastSent.isBefore(now.minusMinutes(30))) {
                try {
                    DeadlineMessageDto message = new DeadlineMessageDto(
                            task.getUser().getEmail(),
                            task.getTitle(),
                            task.getUser().getUsername()
                    );

                    String jsonMessage = objectMapper.writeValueAsString(message);

                    rabbitTemplate.convertAndSend("deadline.queue", jsonMessage);
                    log.info("Sent notification to deadline queue: {}", task.getId());
                } catch (Exception e) {
                    log.error("Error: {}", e.getMessage());
                }
            } else {
                log.info("Skip task id: {} - because already noticed in: {}", taskId, lastSent);
            }

        }
        cleanupCache(now);

    }

    private void cleanupCache(LocalDateTime now) {
        LocalDateTime threshold = now.minusHours(2);
        lastNotificationCache.entrySet().removeIf(entry ->
                entry.getValue().isBefore(threshold));
    }

}