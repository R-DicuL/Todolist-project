package com.km.spring.springboot.todolistproject.service;

import com.km.spring.springboot.todolistproject.dto.Task;
import com.km.spring.springboot.todolistproject.entity.TaskEntity;
import com.km.spring.springboot.todolistproject.entity.TaskStatus;
import com.km.spring.springboot.todolistproject.exceptions.GlobalExceptionHandler;
import com.km.spring.springboot.todolistproject.repository.TaskRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

import java.util.List;
import java.util.stream.Collectors;


@Service
public class TaskService {
    private final TaskRepository repository;

    private static final Logger log = LoggerFactory.getLogger(TaskService.class);

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    public Task getTaskById(Long id) {
        TaskEntity taskEntity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Task by" + id + " id not found"));
        return toDomainTask(taskEntity);
    }

    public List<Task> getAllTask() {

        List<TaskEntity> allEntities = repository.findAll();
        return allEntities.stream()
                .map(this::toDomainTask).collect(Collectors.toList());
    }

    public Task createTask(Task taskToAdd) {

        if (taskToAdd.endDate().isBefore((taskToAdd.startDate()).atStartOfDay())) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }
        var taskToCreate = new TaskEntity(
                null,
                taskToAdd.title(),
                taskToAdd.description(),
                taskToAdd.startDate(),
                taskToAdd.endDate(),
                TaskStatus.ACTIVE);
        var savedEntity = repository.save(taskToCreate);

        return toDomainTask(savedEntity);
    }

    public Task updateTask(Long id, Task taskToUpdate) {

        if (taskToUpdate.endDate().isBefore((taskToUpdate.startDate()).atStartOfDay())) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }

        var taskEntity = repository.findById(id).orElseThrow(() -> new RuntimeException("Task id:" + id + " not found"));

        if (taskEntity.getStatus() != TaskStatus.ACTIVE) {
            throw new RuntimeException("You can not to update task without ACTIVE status");
        }

        var taskToSave = new TaskEntity(
                taskEntity.getId(),
                taskToUpdate.title(),
                taskToUpdate.description(),
                taskToUpdate.startDate(),
                taskToUpdate.endDate(),
                TaskStatus.ACTIVE);

        var updatedTask = repository.save(taskToSave);

        log.info("Task id:{} updated successfully", updatedTask.getId());
        return toDomainTask(updatedTask);

    }


    public void deleteTask(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Task id:" + id + " not found");
        }

        if (repository.findById(id).get().getStatus() != TaskStatus.CANCELLED) {
            throw new RuntimeException("You can not delete task without CANCELLED status");
        }

        repository.deleteById(id);
        log.info("Task id:{} deleted successfully", id);
    }

    @Transactional
    public void cancelTask(Long id) {

        repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Task id:" + id + " not found"));
        if(repository.findById(id).get().getStatus() != TaskStatus.ACTIVE) {
            throw new RuntimeException("You can not cancel task without ACTIVE status");
        }
        if(repository.findById(id).get().getStatus()==TaskStatus.CANCELLED) {
            throw new RuntimeException("The task already has the CANCELLED status");
        }

        repository.setStatus(id, TaskStatus.CANCELLED);
        log.info("The task has been cancelled");
    }

    private Task toDomainTask(TaskEntity task) {
        return new Task(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStartDate(),
                task.getEndDate(),
                task.getStatus());
    }


}
