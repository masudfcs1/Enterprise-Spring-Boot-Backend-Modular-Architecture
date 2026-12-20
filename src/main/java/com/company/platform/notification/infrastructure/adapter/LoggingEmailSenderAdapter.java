package com.company.platform.notification.infrastructure.adapter;

import com.company.platform.notification.application.port.EmailSenderPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Default non-external email adapter for local/dev environments.
 * Swap with an SMTP / SES / SendGrid adapter implementing {@link EmailSenderPort} in production.
 */
@Component
public class LoggingEmailSenderAdapter implements EmailSenderPort {

    private static final Logger log = LoggerFactory.getLogger(LoggingEmailSenderAdapter.class);
    private final String fromAddress;

    public LoggingEmailSenderAdapter(@Value("${app.mail.from:no-reply@company.com}") String fromAddress) {
        this.fromAddress = fromAddress;
    }

    @Override
    public void send(String toEmail, String subject, String body) {
        log.info("MAIL [from={} to={} subject={}] bodyLength={}", fromAddress, toEmail, subject, body.length());
    }
}
