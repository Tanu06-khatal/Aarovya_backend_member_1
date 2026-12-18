package com.aarovya.service;

import org.springframework.beans.factory.annotation.Value;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    private final String fromEmail;

    public EmailService(
            JavaMailSender mailSender,
            @Value("${app.mail.from}") String fromEmail) {

        this.mailSender = mailSender;
        this.fromEmail = fromEmail;
    }

    public void sendEmail(
            String to,
            String subject,
            String message) {

        SimpleMailMessage mail =
                new SimpleMailMessage();

        mail.setFrom(fromEmail);
        mail.setTo(to);
        mail.setSubject(subject);
        mail.setText(message);

        mailSender.send(mail);
    }

    public void sendVerificationEmail(
            String email,
            String token) {

        String subject =
                "AAROVYA - Verify your email";

        String message =
                "Welcome to AAROVYA.\n\n"
                + "Your email verification token is:\n\n"
                + token
                + "\n\n"
                + "This token is valid for a limited time.\n"
                + "Do not share this token with anyone.\n\n"
                + "AAROVYA Team";

        sendEmail(email, subject, message);
    }

    public void sendPasswordResetEmail(
            String email,
            String token) {

        String subject =
                "AAROVYA - Password reset";

        String message =
                "A password reset was requested "
                + "for your AAROVYA account.\n\n"
                + "Your password reset token is:\n\n"
                + token
                + "\n\n"
                + "Do not share this token with anyone.\n"
                + "If you did not request a password reset, "
                + "ignore this email.\n\n"
                + "AAROVYA Team";

        sendEmail(email, subject, message);
    }

    public void sendPasswordChangedEmail(String email) {

        String subject =
                "AAROVYA - Password changed";

        String message =
                "Your AAROVYA account password "
                + "has been changed.\n\n"
                + "If you did not perform this action, "
                + "contact support immediately.\n\n"
                + "AAROVYA Team";

        sendEmail(email, subject, message);
    }
}