package com.chamo.chamobilletera.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class MailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String sender;

    public void sendToken(String destination, String token) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(sender);
        message.setTo(destination);
        message.setSubject("Confirmation code - ChamoBilletera");
        message.setText("Your confirmation code is: " + token + "\n\nThis code expires in 15 minutes.");
        mailSender.send(message);
        log.info("Token sent to email {}", destination);
    }
}
