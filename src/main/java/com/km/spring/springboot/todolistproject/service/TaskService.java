package com.km.spring.springboot.todolistproject.service;

import com.km.spring.springboot.todolistproject.dto.TaskDto;
import com.km.spring.springboot.todolistproject.entity.TaskEntity;
import com.km.spring.springboot.todolistproject.entity.TaskStatus;
import com.km.spring.springboot.todolistproject.entity.UserEntity;
import com.km.spring.springboot.todolistproject.repository.TaskRepository;
import com.km.spring.springboot.todolistproject.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class TaskService {
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    private static final Logger log = LoggerFactory.getLogger(TaskService.class);

    private UserEntity getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        if(username == null) {
            throw new RuntimeException("User is null");
        }

        return userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
    }

    private void checkTaskOwner(TaskEntity task, UserEntity user) {
        if(!task.getUser().getId().equals(user.getId())) {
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
        if(!expiredTasks.isEmpty()) {
            expiredTasks.forEach(task -> {
                task.setStatus(TaskStatus.FAILED);
            });
            taskRepository.saveAll(expiredTasks);
        }
    }

    public TaskDto getTaskById(Long id) {
        UserEntity currentUser = getCurrentUser();
        checkAndUpdateExpiredTasksForUser(currentUser);

        TaskEntity taskEntity = taskRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Task by" + id + " id not found"));
        checkTaskOwner(taskEntity, currentUser);

        return toDomainTask(taskEntity);
    }

    public List<TaskDto> getAllTask() {
        var currentUser = getCurrentUser();
        checkAndUpdateExpiredTasksForUser(currentUser);

        List<TaskEntity> allEntities = taskRepository.findByUserId(currentUser.getId());

        return allEntities.stream()
                .map(this::toDomainTask).collect(Collectors.toList());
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

        return toDomainTask(savedEntity);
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

        log.info("Task id:{} updated successfully", updatedTask.getId());
        return toDomainTask(updatedTask);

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
        log.info("Task id:{} deleted successfully", id);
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
        log.info("The task has been cancelled");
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
    public void forceCheckExpiredTasks(){
        var currentUser = getCurrentUser();
        checkAndUpdateExpiredTasksForUser(currentUser);
    }

}
