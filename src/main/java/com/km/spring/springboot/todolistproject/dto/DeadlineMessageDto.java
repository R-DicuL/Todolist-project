package com.km.spring.springboot.todolistproject.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DeadlineMessageDto implements Serializable {
    private String email;
    private String taskName;
    private String username;
}
