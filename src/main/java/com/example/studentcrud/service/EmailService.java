package com.example.studentcrud.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String senderEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    // SEND WELCOME EMAIL
    public void sendWelcomeEmail(String email, String name) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(senderEmail);
        message.setTo(email);

        message.setSubject("Welcome Onboard - Student Account Created");

        message.setText(
                "Dear " + name + ",\n\n" +

                "Welcome onboard!\n\n" +

                "Your student account has been created successfully.\n\n" +

                "Your account details:\n" +
                "Name: " + name + "\n" +
                "Email: " + email + "\n" +
                "Password: The password you selected during registration.\n\n" +

                "Thank you for registering.\n\n" +

                "Regards,\n" +
                "Student Management Team"
        );

        mailSender.send(message);
    }

    // SEND OTP VERIFICATION EMAIL
    public void sendOtpEmail(String email, String name, String otp) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(senderEmail);
        message.setTo(email);

        message.setSubject("Student Account - Login OTP Verification");

        message.setText(
                "Dear " + name + ",\n\n" +

                "We received a login request for your student account.\n\n" +

                "Your One-Time Password (OTP) is: " + otp + "\n\n" +

                "This OTP is valid for 5 minutes.\n\n" +

                "Please do not share this OTP with anyone.\n\n" +

                "If you did not request this OTP, please ignore this email.\n\n" +

                "Regards,\n" +
                "Student Management Team"
        );

        mailSender.send(message);
    }
}