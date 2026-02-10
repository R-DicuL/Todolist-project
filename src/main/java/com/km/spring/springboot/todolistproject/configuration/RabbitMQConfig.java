package com.km.spring.springboot.todolistproject.configuration;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Bean
    public Queue deadlineQueue() {
        return new Queue("deadline.queue", true);
    }

}
