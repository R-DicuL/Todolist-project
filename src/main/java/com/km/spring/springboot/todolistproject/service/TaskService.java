package com.km.spring.springboot.todolistproject.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.km.spring.springboot.todolistproject.dto.TaskDto;
import com.km.spring.springboot.todolistproject.entity.TaskEntity;
import com.km.spring.springboot.todolistproject.entity.TaskStatus;
import com.km.spring.springboot.todolistproject.entity.UserEntity;
import com.km.spring.springboot.todolistproject.repository.TaskRepository;
import com.km.spring.springboot.todolistproject.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaskService {
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final TaskCacheService taskCacheService;


    private UserEntity getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        if (username == null) {
            throw new RuntimeException("User is null");
        }

        return userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
    }

    private void checkTaskOwner(TaskEntity task, UserEntity user) {
        if (!task.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("You haven't access this task");
        }
    }

    public void checkAndUpdateExpiredTasksForUser(UserEntity user) {
        LocalDateTime now = LocalDateTime.now();

        List<TaskEntity> expiredTasks = taskRepository.findByUserIdAndStatusAndEndDateBefore(
                user.getId(),
                TaskStatus.ACTIVE,
                now
        );
        if (!expiredTasks.isEmpty()) {
            expiredTasks.forEach(task -> {
                task.setStatus(TaskStatus.FAILED);
            });
            taskRepository.saveAll(expiredTasks);
            log.info("Marked {} tasks as FAILED for user: {}", expiredTasks.size(), user.getId());
        }
    }

    public List<TaskDto> getAllTask() {
        var currentUser = getCurrentUser();
        Long userId = currentUser.getId();

        return taskCacheService.getUserTasks(userId)
                .orElseGet(() -> {
            log.info("Loading tasks from database for user: {}", userId);
            checkAndUpdateExpiredTasksForUser(currentUser);

            List<TaskEntity> allEntities = taskRepository.findByUserId(currentUser.getId());
            List<TaskDto> tasks = allEntities.stream()
                    .map(this::toDomainTask)
                    .collect(Collectors.toList());

            taskCacheService.putUserTasks(userId, tasks);
            log.info("Cached {} tasks for user: {}", tasks.size(), userId);
            return tasks;
        });
    }

    public TaskDto getTaskById(Long id) {
        UserEntity currentUser = getCurrentUser();
        checkAndUpdateExpiredTasksForUser(currentUser);

        TaskEntity taskEntity = taskRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Task by" + id + " id not found"));

        checkTaskOwner(taskEntity, currentUser);

        return toDomainTask(taskEntity);
    }

    @Transactional
    public TaskDto createTask(TaskDto taskDtoToAdd) {
        var currentUser = getCurrentUser();

        if (taskDtoToAdd.endDate().isBefore((taskDtoToAdd.startDate()).atStartOfDay())) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }

        var taskToCreate = new TaskEntity(
                null,
                taskDtoToAdd.title(),
                taskDtoToAdd.description(),
                taskDtoToAdd.startDate(),
                taskDtoToAdd.endDate(),
                currentUser,
                TaskStatus.ACTIVE);

        var savedEntity = taskRepository.save(taskToCreate);
        var result = toDomainTask(savedEntity);

        taskCacheService.removeUserTasks(currentUser.getId());
        log.info("Task created, cache removed for user: {}", currentUser.getId());

        return result;
    }

    @Transactional
    public TaskDto updateTask(Long id, TaskDto taskDtoToUpdate) {

        var currentUser = getCurrentUser();

        if (taskDtoToUpdate.endDate().isBefore((taskDtoToUpdate.startDate()).atStartOfDay())) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }

        var taskEntity = taskRepository.findById(id).
                orElseThrow(() -> new RuntimeException("Task id:" + id + " not found"));

        if (taskEntity.getStatus() != TaskStatus.ACTIVE) {
            throw new RuntimeException("You can not to update task without ACTIVE status");
        }

        checkTaskOwner(taskEntity, currentUser);

        var taskToSave = new TaskEntity(
                taskEntity.getId(),
                taskDtoToUpdate.title(),
                taskDtoToUpdate.description(),
                taskDtoToUpdate.startDate(),
                taskDtoToUpdate.endDate(),
                currentUser,
                TaskStatus.ACTIVE);

        var updatedTask = taskRepository.save(taskToSave);
        var result = toDomainTask(updatedTask);

        taskCacheService.removeUserTasks(currentUser.getId());
        log.info("Task id:{} updated successfully, cache removed for user: {}", updatedTask.getId(),
                currentUser.getId());
        return result;

    }

    @Transactional
    public void deleteTask(Long id) {
        var currentUser = getCurrentUser();

        var taskEntity = taskRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Task by" + id + " id not found"));

        if (taskEntity.getStatus() != TaskStatus.CANCELLED) {
            throw new RuntimeException("You can not delete task without CANCELLED status");
        }

        checkTaskOwner(taskEntity, currentUser);

        taskRepository.deleteById(id);

        taskCacheService.removeUserTasks(currentUser.getId());
        log.info("Task id:{} deleted successfully, cache removed for user: {}", id,
                currentUser.getId());
    }

    @Transactional
    public void cancelTask(Long id) {
        var currentUser = getCurrentUser();

        var task = taskRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Task id:" + id + " not found"));
        if (task.getStatus() == TaskStatus.CANCELLED) {
            throw new IllegalStateException("The task already has the CANCELLED status");
        }
        if (task.getStatus() != TaskStatus.ACTIVE) {
            throw new IllegalStateException("You cannot cancel task without ACTIVE status");
        }

        checkTaskOwner(task, currentUser);

        taskRepository.setStatus(id, TaskStatus.CANCELLED);
        taskRepository.save(task);

        taskCacheService.removeUserTasks(currentUser.getId());
        log.info("The task has been cancelled, cache removed for user: {}", currentUser.getId());
    }

    private TaskDto toDomainTask(TaskEntity task) {
        return new TaskDto(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStartDate(),
                task.getEndDate(),
                task.getUser().getId(),
                task.getStatus());
    }

    @Transactional
    public void forceCheckExpiredTasks() {
        var currentUser = getCurrentUser();
        checkAndUpdateExpiredTasksForUser(currentUser);

        taskCacheService.removeUserTasks(currentUser.getId());
        log.info("Force check completed, cache removed for user: {}", currentUser.getId());
    }

}
