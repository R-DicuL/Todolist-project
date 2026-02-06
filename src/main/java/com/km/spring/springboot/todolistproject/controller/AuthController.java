package com.km.spring.springboot.todolistproject.controller;

import com.km.spring.springboot.todolistproject.dto.AuthResponseDto;
import com.km.spring.springboot.todolistproject.dto.LoginRequestDto;
import com.km.spring.springboot.todolistproject.dto.LoginResponseDto;
import com.km.spring.springboot.todolistproject.dto.RegisterRequestDto;
import com.km.spring.springboot.todolistproject.entity.UserEntity;
import com.km.spring.springboot.todolistproject.service.AuthService;
import com.km.spring.springboot.todolistproject.service.UserDetailsServiceImpl;
import com.km.spring.springboot.todolistproject.utils.JwtTokenManager;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponseDto> register(@Valid @RequestBody RegisterRequestDto request) {
        AuthResponseDto response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@Valid @RequestBody LoginRequestDto request) {
        LoginResponseDto response = authService.login(request);
        return ResponseEntity.ok(response);
    }

}
