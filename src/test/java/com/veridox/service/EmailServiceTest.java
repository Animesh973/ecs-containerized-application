package com.veridox.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import sibApi.TransactionalEmailsApi;
import sibModel.CreateSmtpEmail;
import sibModel.SendSmtpEmail;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmailServiceTest {

    @Mock
    private TransactionalEmailsApi transactionalEmailsApi;

    @Mock
    private CreateSmtpEmail response;

    @Test
    void submitsEmailToBrevoAndReturnsAfterAcceptance() throws Exception {
        when(transactionalEmailsApi.sendTransacEmail(any(SendSmtpEmail.class))).thenReturn(response);
        when(response.getMessageId()).thenReturn("brevo-message-id");
        EmailService emailService = new EmailService(
                transactionalEmailsApi,
                "test-api-key",
                "verified@example.com",
                "Veridox");

        emailService.sendEmail("recipient@example.com", "Subject", "Body");

        verify(transactionalEmailsApi).sendTransacEmail(any(SendSmtpEmail.class));
    }

    @Test
    void refusesToSubmitEmailWithoutApiKey() {
        EmailService emailService = new EmailService(
                transactionalEmailsApi,
                "",
                "verified@example.com",
                "Veridox");

        assertThrows(IllegalStateException.class,
                () -> emailService.sendEmail("recipient@example.com", "Subject", "Body"));
        verifyNoInteractions(transactionalEmailsApi);
    }
}
