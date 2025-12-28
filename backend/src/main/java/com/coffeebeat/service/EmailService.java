package com.coffeebeat.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    @Autowired
    private JavaMailSender mailSender;

    @Value("")
    private String frontendUrl;

    @Value("")
    private String adminEmail;

    public void sendInviteEmail(String toEmail, String role, String token) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(adminEmail);
            message.setTo(toEmail);
            message.setSubject("Invitation to Join Coffee Beat Team");
            message.setText(buildInviteEmailBody(role, token));
            
            mailSender.send(message);
            logger.info("Invite email sent successfully to {}", toEmail);
        } catch (Exception e) {
            logger.error("Failed to send invite email to {}: {}", toEmail, e.getMessage(), e);
            throw new RuntimeException("Failed to send invitation email: " + e.getMessage(), e);
        }
    }

    private String buildInviteEmailBody(String role, String token) {
        String registrationUrl = frontendUrl + "/register?token=" + token;
        
        return String.format(
            "Dear Team Member,\n\n" +
            "You have been invited to join the Coffee Beat team as a %s!\n\n" +
            "Please use the following information to register:\n\n" +
            "Registration Link: %s\n" +
            "Invite Token: %s\n\n" +
            "Steps to register:\n" +
            "1. Click on the registration link above\n" +
            "2. Enter your details and the invite token\n" +
            "3. Set your password\n" +
            "4. Start using the system!\n\n" +
            "This invitation will expire in 7 days.\n\n" +
            "If you have any questions, please contact the admin.\n\n" +
            "Best regards,\n" +
            "Coffee Beat Admin Team",
            role, registrationUrl, token
        );
    }
}
