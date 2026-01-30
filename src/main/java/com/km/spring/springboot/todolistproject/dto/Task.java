package com.km.spring.springboot.todolistproject.dto;

import com.km.spring.springboot.todolistproject.entity.TaskStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record Task(Long id,
                   String title,
                   String description,
                   LocalDate startDate,
                   LocalDateTime endDate,
                   TaskStatus status) {}
