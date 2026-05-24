package com.cms.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class LoggingEmailService implements EmailService {

    private static final Logger log = LoggerFactory.getLogger(LoggingEmailService.class);
    private final String smtpHost;

    public LoggingEmailService(@Value("${spring.mail.host:}") String smtpHost) {
        this.smtpHost = smtpHost;
    }

    @Override
    public void sendPasswordResetOtp(String email, String otp) {
        if (smtpHost == null || smtpHost.isBlank()) {
            log.warn("SMTP not configured; password reset OTP for email={} otp={}", email, otp);
            return;
        }
        log.info("Password reset OTP email queued email={} smtpHost={}", email, smtpHost);
        // Real SMTP transport can be added behind this abstraction without changing controllers.
    }
}
