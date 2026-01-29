package com.km.spring.springboot.todolistproject.controller;

import com.km.spring.springboot.todolistproject.entity.Tasks;
import com.km.spring.springboot.todolistproject.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.config.Task;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class TaskController {

    private static final Logger log = LoggerFactory.getLogger(TaskController.class);

    private final TaskService taskService;

    @GetMapping("/{id}")
    public String getTaskById(@PathVariable("id") String id) {
        log.info("Called task by id: {}", id);
        return taskService.getTaskById(Long.valueOf(id));
    }

    @GetMapping
    public List<String> getAllTasks() {
        log.info("Called all tasks");
        return taskService.getAllTasks();
    }

    @PostMapping
    public Tasks addTask(@RequestBody Tasks taskToAdd) {
        log.info("Called add task");
        return TaskService.addTask(taskToAdd);
    }
}
