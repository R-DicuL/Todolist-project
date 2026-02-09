package com.km.spring.springboot.todolistproject;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableConfigurationProperties
@EnableScheduling
public class TodolistProjectApplication {

    public static void main(String[] args) {
        SpringApplication.run(TodolistProjectApplication.class, args);
    }

}
