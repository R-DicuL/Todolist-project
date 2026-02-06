package com.km.spring.springboot.todolistproject.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Null;

public record UserDto(
        @Null
        Long id,

        @NotBlank
        String username,

        @NotBlank
        String email,

        @NotBlank
        int taskCount
        ){}
