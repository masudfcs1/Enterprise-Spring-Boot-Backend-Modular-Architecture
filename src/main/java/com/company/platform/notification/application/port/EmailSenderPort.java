package com.company.platform.notification.application.port;

public interface EmailSenderPort {
    void send(String toEmail, String subject, String body);
}
