package com.campus.notificationlab.service;

import com.campus.notificationlab.config.AlertAuditRecorder;
import com.campus.notificationlab.sender.NotificationSender;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

/**
 * Orchestrates Campus Lost & Found alerts using STRICT constructor injection only.
 * - defaultSender receives @Primary (EmailNotificationSender)
 * - urgentSmsSender receives @Qualifier("smsSender") (SmsNotificationSender)
 * - auditRecorder receives the explicit @Bean from AppConfig
 */
@Service
public class CampusNotificationService {

    private final NotificationSender defaultSender;
    private final NotificationSender urgentSmsSender;
    private final AlertAuditRecorder auditRecorder;

    public CampusNotificationService(
            NotificationSender defaultSender,
            @Qualifier("smsSender") NotificationSender urgentSmsSender,
            AlertAuditRecorder auditRecorder
    ) {
        this.defaultSender = defaultSender;
        this.urgentSmsSender = urgentSmsSender;
        this.auditRecorder = auditRecorder;
    }

    @PostConstruct
    public void init() {
        System.out.printf("[LIFECYCLE @PostConstruct] CampusNotificationService wired (default=%s, urgent=%s)%n",
                defaultSender.channel(), urgentSmsSender.channel());
    }

    public String sendMatchAlert(String studentEmail, String itemTitle) {
        String result = defaultSender.send(studentEmail, "Match Found (FR3)", "Potential match for " + itemTitle);
        auditRecorder.record(defaultSender.channel(), studentEmail);
        return result;
    }

    public String sendHandoverReadySms(String phone, String claimId) {
        String result = urgentSmsSender.send(phone, "Handover Ready (FR5)", "Collect approved claim " + claimId + " at Security Desk");
        auditRecorder.record(urgentSmsSender.channel(), phone);
        return result;
    }

    public NotificationSender getDefaultSender() {
        return defaultSender;
    }

    public NotificationSender getUrgentSmsSender() {
        return urgentSmsSender;
    }

    @PreDestroy
    public void destroy() {
        System.out.println("[LIFECYCLE @PreDestroy]    CampusNotificationService closing cleanly.");
    }
}
