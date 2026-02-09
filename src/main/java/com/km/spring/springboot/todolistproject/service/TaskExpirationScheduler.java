package com.km.spring.springboot.todolistproject.service;

import com.km.spring.springboot.todolistproject.repository.TaskRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class TaskExpirationScheduler {
    private final TaskRepository taskRepository;

    @Scheduled(fixedRate = 60000)
    @Transactional
    public void updateExpiredTasks() {
        LocalDateTime now = LocalDateTime.now();

        int updateCount = taskRepository.markAllExpiredTasksAsFailed(now);

        if(updateCount>0) {
            log.info("Кол-во проваленных задач обновлено и составляет {}", updateCount);
        }
    }
}