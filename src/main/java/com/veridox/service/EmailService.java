package com.veridox.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import sendinblue.ApiException;
import sibApi.TransactionalEmailsApi;
import sibModel.CreateSmtpEmail;
import sibModel.SendSmtpEmail;
import sibModel.SendSmtpEmailSender;
import sibModel.SendSmtpEmailTo;

import java.util.List;

@Service
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    private final TransactionalEmailsApi transactionalEmailsApi;
    private final String brevoApiKey;
    private final String senderEmail;
    private final String senderName;

    public EmailService(
            TransactionalEmailsApi transactionalEmailsApi,
            @Value("${brevo.api.key:}") String brevoApiKey,
            @Value("${app.email.sender:}") String senderEmail,
            @Value("${app.email.sender.name:Veridox}") String senderName) {
        this.transactionalEmailsApi = transactionalEmailsApi;
        this.brevoApiKey = brevoApiKey;
        this.senderEmail = senderEmail;
        this.senderName = senderName;
    }

    public void sendEmail(String toEmail, String subject, String body) {
        if (brevoApiKey.isBlank()) {
            throw new IllegalStateException("BREVO_API_KEY must be configured");
        }
        if (senderEmail.isBlank()) {
            throw new IllegalStateException("EMAIL_SENDER must be configured as a verified Brevo sender");
        }

        SendSmtpEmail email = new SendSmtpEmail();
        email.sender(new SendSmtpEmailSender().email(senderEmail).name(senderName));
        email.to(List.of(new SendSmtpEmailTo().email(toEmail)));
        email.subject(subject);
        email.textContent(body);

        try {
            CreateSmtpEmail response = transactionalEmailsApi.sendTransacEmail(email);
            logger.info("Brevo accepted transactional email; messageId={}", response.getMessageId());
        } catch (ApiException e) {
            logger.error("Brevo rejected the transactional email request (HTTP {})", e.getCode(), e);
            throw new IllegalStateException("Failed to submit email via Brevo", e);
        }
    }

    public void sendOtpEmail(String toEmail, String otp) {
        String subject = "Your Veridox OTP";
        String body = "Your verification code is: " + otp + "\n\nThis code expires in 1 minute.";
        sendEmail(toEmail, subject, body);
    }

    public void sendResetPasswordEmail(String toEmail, String otp) {
        String subject = "Reset Your Password - Veridox";
        String body = "You requested a password reset."
                + "\n\nYour reset code is: " + otp
                + "\n\nThis code expires in 1 minute."
                + "\n\nIf you did not request this, please ignore this email.";
        sendEmail(toEmail, subject, body);
    }
}
