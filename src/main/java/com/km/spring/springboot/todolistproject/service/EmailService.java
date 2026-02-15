package com.km.spring.springboot.todolistproject.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    public void sendDeadlineWarning(String email, String taskName, String userName){
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setSubject("Your task is going to deadline! " + taskName);
        message.setText("Hello, " + userName + "!\n\n" + " Task " + taskName + " is going to deadline!");

        mailSender.send(message);
        log.info("Sending deadline warning");
    }

}
