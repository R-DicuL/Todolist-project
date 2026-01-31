package com.km.spring.springboot.todolistproject.service;

import com.km.spring.springboot.todolistproject.dto.Task;
import com.km.spring.springboot.todolistproject.entity.TaskEntity;
import com.km.spring.springboot.todolistproject.entity.TaskStatus;
import com.km.spring.springboot.todolistproject.repository.TaskRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Service
public class TaskService {
    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    public Task getTaskById(Long id) {
        TaskEntity taskEntity = repository.findById(id)
                .orElseThrow(()-> new RuntimeException("Task id:"+id+" not found"));
        return toDomainTask(taskEntity);
    }

    public List<Task> getAllTasks() {

        List<TaskEntity> allEntities = repository.findAll();
        return allEntities.stream()
                .map(this::toDomainTask).collect(Collectors.toList());
    }

    public Task createTask(Task taskToAdd) {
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

        var taskEntity = repository.findById(id).orElseThrow(()-> new RuntimeException("Task id:"+id+" not found"));
        if(taskEntity.getStatus() != TaskStatus.ACTIVE) {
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

        return toDomainTask(updatedTask);
    }


    public void deleteTask(Long id) {
        if(!repository.existsById(id)) {
            throw new RuntimeException("Task id:"+id+" not found");
        }

        if(repository.findById(id).get().getStatus()!=TaskStatus.CANCELLED) {
            throw new RuntimeException("You can not delete task without CANCELLED status");
        }
        repository.deleteById(id);
    }

    @Transactional
    public void cancelTask(Long id) {
        if(!repository.existsById(id)) {
            throw new RuntimeException("Task id:"+id+" not found");
        }
        repository.setStatus(id, TaskStatus.CANCELLED);
    }

    private Task toDomainTask(TaskEntity task){
        return new Task(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStartDate(),
                task.getEndDate(),
                task.getStatus());
    }


}
