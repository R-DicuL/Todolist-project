package com.km.spring.springboot.todolistproject;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class TodolistProjectApplication {

    public static void main(String[] args) {
        SpringApplication.run(TodolistProjectApplication.class, args);
    }

}
