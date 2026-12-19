package com.veridox.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.MessageAttributeValue;
import software.amazon.awssdk.services.sns.model.PublishRequest;

import java.util.Map;
import java.util.regex.Pattern;

@Service
public class SmsService {

    private static final Logger logger = LoggerFactory.getLogger(SmsService.class);
    private static final Pattern E164_PHONE_NUMBER = Pattern.compile("^\\+[1-9]\\d{7,14}$");

    private final SnsClient snsClient;

    public SmsService(SnsClient snsClient) {
        this.snsClient = snsClient;
    }

    public void sendOtpSms(String mobileNumber, String otp) {
        sendSms(mobileNumber,
                "Your Veridox verification code is " + otp + ". It expires in 1 minute.");
    }

    public void sendResetPasswordSms(String mobileNumber, String otp) {
        sendSms(mobileNumber,
                "Your Veridox password reset code is " + otp
                        + ". It expires in 1 minute. If you did not request this, please ignore this message.");
    }

    private void sendSms(String mobileNumber, String message) {
        if (mobileNumber == null || !E164_PHONE_NUMBER.matcher(mobileNumber).matches()) {
            throw new IllegalArgumentException("A mobile number in E.164 format is required to send SMS");
        }

        PublishRequest request = PublishRequest.builder()
                .phoneNumber(mobileNumber)
                .message(message)
                .messageAttributes(Map.of(
                        "AWS.SNS.SMS.SMSType",
                        MessageAttributeValue.builder()
                                .dataType("String")
                                .stringValue("Transactional")
                                .build()))
                .build();

        try {
            snsClient.publish(request);
        } catch (SdkException e) {
            logger.error("Failed to send SMS via Amazon SNS", e);
            throw new IllegalStateException("Failed to send SMS via Amazon SNS", e);
        }

        logger.info("SMS sent via Amazon SNS");
    }
}
