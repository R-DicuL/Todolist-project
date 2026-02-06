package com.km.spring.springboot.todolistproject.service;

import com.km.spring.springboot.todolistproject.configuration.PasswordEncoderConfig;
import com.km.spring.springboot.todolistproject.dto.AuthResponseDto;
import com.km.spring.springboot.todolistproject.dto.LoginRequestDto;
import com.km.spring.springboot.todolistproject.dto.LoginResponseDto;
import com.km.spring.springboot.todolistproject.dto.RegisterRequestDto;
import com.km.spring.springboot.todolistproject.entity.UserEntity;
import com.km.spring.springboot.todolistproject.repository.UserRepository;
import com.km.spring.springboot.todolistproject.utils.JwtTokenManager;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoderConfig passwordEncoder;
    private AuthenticationManager authenticationManager;
    private final JwtTokenManager jwtTokenManager;

    @Transactional
    public AuthResponseDto register(RegisterRequestDto request) {
        log.info("Registering user: {}", request.getUsername());


        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username is already in use");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email is already in use");
        }

        UserEntity user = new UserEntity();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.passwordEncoder().encode(request.getPassword()));
        user.setEmail(request.getEmail());

        UserEntity savedUser = userRepository.save(user);

       Authentication authentication = authenticationManager
               .authenticate(new UsernamePasswordAuthenticationToken(
                       request.getUsername(),
                       request.getPassword()));

       SecurityContextHolder.getContext().setAuthentication(authentication);

        String token = jwtTokenManager.generateToken(savedUser);

       return new AuthResponseDto(
               token,
               savedUser.getUsername(),
               savedUser.getEmail(),
               savedUser.getId()
       );
    }

    public LoginResponseDto login(LoginRequestDto request) {
        log.info("Login request: {}", request.getUsername());

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        UserEntity user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        String token = jwtTokenManager.generateToken(user);

        return new LoginResponseDto(token);
    }
}
