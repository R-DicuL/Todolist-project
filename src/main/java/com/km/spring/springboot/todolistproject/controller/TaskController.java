package com.km.spring.springboot.todolistproject.controller;

import com.km.spring.springboot.todolistproject.dto.TaskDto;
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
    public ResponseEntity<TaskDto> getTaskById(@PathVariable("id") Long id) {
        log.info("Called task by id: {}", id);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(taskService.getTaskById(id));
    }

    @GetMapping
    public ResponseEntity<List<TaskDto>> getAllTask() {
        log.info("Called all tasks");
        return ResponseEntity.ok(taskService.getAllTask());
    }

    @PostMapping
    public ResponseEntity<TaskDto> createTask(@Valid @RequestBody TaskDto taskDtoToAdd) {
        log.info("Called add task");
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(taskService.createTask(taskDtoToAdd));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskDto> updateTask(@Valid @PathVariable("id") Long id,
                                              @RequestBody TaskDto taskDtoToUpdate) {
        log.info("Called update task id={}", taskDtoToUpdate.id());
        return ResponseEntity.ok(taskService.updateTask(id, taskDtoToUpdate));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable("id") Long id) {
        log.info("Called delete task id={}", id);
        taskService.deleteTask(id);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<Void> cancelTask(@PathVariable("id") Long id) {
        log.info("Called cancel task id={}", id);
        taskService.cancelTask(id);
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
