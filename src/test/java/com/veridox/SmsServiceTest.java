package com.veridox;

import com.veridox.service.SmsService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.PublishRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class SmsServiceTest {

    @Mock
    private SnsClient snsClient;

    @Test
    void sendOtpSmsPublishesTransactionalMessageToE164Number() {
        SmsService smsService = new SmsService(snsClient);

        smsService.sendOtpSms("+61412345678", "123456");

        ArgumentCaptor<PublishRequest> requestCaptor = ArgumentCaptor.forClass(PublishRequest.class);
        verify(snsClient).publish(requestCaptor.capture());
        PublishRequest request = requestCaptor.getValue();

        assertEquals("+61412345678", request.phoneNumber());
        assertEquals("Your Veridox verification code is 123456. It expires in 1 minute.", request.message());
        assertEquals("Transactional", request.messageAttributes().get("AWS.SNS.SMS.SMSType").stringValue());
    }

    @Test
    void sendOtpSmsRejectsInvalidPhoneNumber() {
        SmsService smsService = new SmsService(snsClient);

        assertThrows(IllegalArgumentException.class,
                () -> smsService.sendOtpSms("0412345678", "123456"));
        verifyNoInteractions(snsClient);
    }
}
