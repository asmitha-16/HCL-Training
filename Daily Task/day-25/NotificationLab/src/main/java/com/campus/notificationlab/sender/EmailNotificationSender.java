package com.campus.notificationlab.sender;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

/**
 * Primary notification channel for Campus Lost & Found alerts (FR3/FR4/FR7).
 * Marked @Primary so constructor injection without @Qualifier selects Email by default.
 */
@Component("emailSender")
@Primary
public class EmailNotificationSender implements NotificationSender {

    @PostConstruct
    public void onInit() {
        System.out.printf("[LIFECYCLE @PostConstruct] EmailNotificationSender initialized (idHash=%d)%n",
                System.identityHashCode(this));
    }

    @Override
    public String channel() {
        return "EMAIL";
    }

    @Override
    public String send(String recipient, String subject, String message) {
        String receipt = String.format("[EMAIL -> %s] %s | %s", recipient, subject, message);
        System.out.println(receipt);
        return receipt;
    }

    @PreDestroy
    public void onDestroy() {
        System.out.printf("[LIFECYCLE @PreDestroy]    EmailNotificationSender shutting down (idHash=%d)%n",
                System.identityHashCode(this));
    }
}
