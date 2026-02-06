package com.km.spring.springboot.todolistproject;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties
public class TodolistProjectApplication {

    public static void main(String[] args) {
        SpringApplication.run(TodolistProjectApplication.class, args);
    }

}
