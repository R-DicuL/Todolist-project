package com.km.spring.springboot.todolistproject.service;

import com.km.spring.springboot.todolistproject.dto.DeadlineMessageDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeadlineConsumer {

    private final EmailService emailService;
    final ObjectMapper objectMapper;

    @RabbitListener(queues = "deadline.queue")
    public void receiveDeadline(String jsonMessage) {
        try {
            DeadlineMessageDto deadlineMessage = objectMapper.readValue(
                    jsonMessage,
                    DeadlineMessageDto.class
            );
            emailService.sendDeadlineWarning(
                    deadlineMessage.getEmail(),
                    deadlineMessage.getTaskName(),
                    deadlineMessage.getUsername()
            );
            log.info("Email sent to: {}", deadlineMessage.getEmail());
        } catch (Exception e) {
            log.info("Error: {}", e.getMessage());

        }
    }
}
