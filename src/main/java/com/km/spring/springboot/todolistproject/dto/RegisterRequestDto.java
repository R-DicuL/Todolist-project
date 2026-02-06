package com.km.spring.springboot.todolistproject.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RegisterRequestDto {

    @NotBlank
    @Size(min = 2, max = 10)
    private String username;

    @NotBlank
    @Size(min = 6, message = "Password min 6 symbols")
    private String password;

    @NotBlank
    @Email
    private String email;
}
