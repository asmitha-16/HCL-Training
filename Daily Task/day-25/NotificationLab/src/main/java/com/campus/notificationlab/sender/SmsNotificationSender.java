package com.campus.notificationlab.sender;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;

/**
 * Secondary notification channel selected explicitly via @Qualifier("smsSender").
 */
@Component("smsSender")
public class SmsNotificationSender implements NotificationSender {

    @PostConstruct
    public void onInit() {
        System.out.printf("[LIFECYCLE @PostConstruct] SmsNotificationSender initialized (idHash=%d)%n",
                System.identityHashCode(this));
    }

    @Override
    public String channel() {
        return "SMS";
    }

    @Override
    public String send(String recipient, String subject, String message) {
        String receipt = String.format("[SMS -> %s] %s: %s", recipient, subject, message);
        System.out.println(receipt);
        return receipt;
    }

    @PreDestroy
    public void onDestroy() {
        System.out.printf("[LIFECYCLE @PreDestroy]    SmsNotificationSender shutting down (idHash=%d)%n",
                System.identityHashCode(this));
    }
}
