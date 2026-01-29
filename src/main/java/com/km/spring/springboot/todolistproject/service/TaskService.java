package com.km.spring.springboot.todolistproject.service;

import com.km.spring.springboot.todolistproject.entity.Tasks;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Service
public class TaskService {



    public String getTaskById(Long id) {
        return new TaskService().getTaskById(id).toString();
    }

    public List<String> getAllTasks() {
        return new TaskService().getAllTasks();
    }

    public static Tasks addTask(Tasks taskToAdd) {

    }
}
