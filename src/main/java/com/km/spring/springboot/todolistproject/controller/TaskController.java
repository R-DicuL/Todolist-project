package com.km.spring.springboot.todolistproject.controller;

import com.km.spring.springboot.todolistproject.dto.Task;
import com.km.spring.springboot.todolistproject.entity.TaskEntity;
import com.km.spring.springboot.todolistproject.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/tasks")
public class TaskController {

    private static final Logger log = LoggerFactory.getLogger(TaskController.class);

    private final TaskService taskService;

    @GetMapping("/{id}")
    public ResponseEntity<Task> getTaskById(@PathVariable("id") String id) {
        log.info("Called task by id: {}", id);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(taskService.getTaskById(Long.valueOf(id)));
    }

    @GetMapping
    public ResponseEntity<List<Task>> getAllTask() {
        log.info("Called all tasks");
        return ResponseEntity.ok(taskService.getAllTask());
    }

    @PostMapping
    public ResponseEntity<Task> createTask(@Valid @RequestBody Task taskToAdd) {
        log.info("Called add task");
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(taskService.createTask(taskToAdd));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Task> updateTask(@Valid @PathVariable("id") Long id, @RequestBody Task taskToUpdate) {
        log.info("Called update task id={}", taskToUpdate.id());
        var updated = taskService.updateTask(id, taskToUpdate);
        return ResponseEntity.status(HttpStatus.OK).body(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable("id") Long id, TaskEntity taskToDelete) {
        log.info("Called delete task id={}", taskToDelete.getId());
        taskService.deleteTask(id);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @DeleteMapping("/{id}/cancel")
    public ResponseEntity<Void> cancelTask(@PathVariable("id") Long id, TaskEntity taskToCancel) {
        log.info("Called cancel task id={}", taskToCancel.getId());
        taskService.cancelTask(id);
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
