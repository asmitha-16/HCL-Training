package com.campus.notificationlab.sender;

/**
 * Contract for Campus Lost & Found alert delivery channels.
 */
public interface NotificationSender {
    String channel();
    String send(String recipient, String subject, String message);
}
