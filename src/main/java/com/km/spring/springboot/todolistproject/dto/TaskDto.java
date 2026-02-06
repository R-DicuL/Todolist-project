package com.km.spring.springboot.todolistproject.dto;

import com.km.spring.springboot.todolistproject.entity.TaskStatus;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;

import java.time.LocalDate;
import java.time.LocalDateTime;


public record TaskDto(
        @NotNull // @Null
        Long id,

        @NotBlank
        String title,

        @NotBlank
        String description,

        @FutureOrPresent
        @NotNull
        LocalDate startDate,

        @FutureOrPresent
        @NotNull
        LocalDateTime endDate,

        @NotNull
        Long userId,


        TaskStatus status) {}
