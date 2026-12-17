package com.campus.lostandfound.notification.service;

import com.campus.lostandfound.notification.model.Notification;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class NotificationService {
    private final Map<String, Notification> notificationsById = new ConcurrentHashMap<>();
    private final AtomicInteger counter = new AtomicInteger(100);
    private final ExecutorService notificationExecutor = Executors.newFixedThreadPool(
            Math.max(2, Runtime.getRuntime().availableProcessors()),
            runnable -> {
                Thread t = new Thread(runnable, "notification-async-worker");
                t.setDaemon(true);
                return t;
            }
    );

    public record BulkNotificationRequest(
            String userId,
            String title,
            String message,
            String type,
            String referenceId
    ) {}

    public record BulkNotificationOutcome(
            String userId,
            boolean delivered,
            Notification notification,
            String statusMessage
    ) {}

    public Notification sendNotification(String userId, String title, String message, String type, String referenceId) {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("Recipient userId must not be blank");
        }
        String id = "NOTIF-" + counter.incrementAndGet();
        Notification notif = new Notification(id, userId.strip(), title, message, type, referenceId, false, Instant.now());
        notificationsById.put(id, notif);
        return notif;
    }

    /**
     * Dispatches bulk notifications concurrently using CompletableFuture.allOf + exceptionally.
     */
    public CompletableFuture<List<BulkNotificationOutcome>> sendBulkNotificationsAsync(
            List<BulkNotificationRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            return CompletableFuture.completedFuture(List.of());
        }

        List<CompletableFuture<BulkNotificationOutcome>> tasks = requests.stream()
                .map(req -> CompletableFuture
                        .supplyAsync(() -> sendNotification(
                                req.userId(), req.title(), req.message(), req.type(), req.referenceId()), notificationExecutor)
                        .thenApply(n -> new BulkNotificationOutcome(n.recipientUserId(), true, n, "DELIVERED"))
                        .exceptionally(ex -> {
                            Throwable cause = ex instanceof CompletionException && ex.getCause() != null
                                    ? ex.getCause() : ex;
                            return new BulkNotificationOutcome(
                                    req.userId(), false, null, "FAILED_RECOVERED: " + cause.getMessage());
                        }))
                .toList();

        return CompletableFuture.allOf(tasks.toArray(new CompletableFuture[0]))
                .thenApply(ignored -> tasks.stream().map(CompletableFuture::join).toList());
    }

    public List<Notification> getNotificationsForUser(String userId) {
        return notificationsById.values().stream()
                .filter(n -> n.recipientUserId().equalsIgnoreCase(userId) || "ALL".equalsIgnoreCase(n.recipientUserId()))
                .sorted(Comparator.comparing(Notification::timestamp).reversed())
                .toList();
    }

    public void markAsRead(String id) {
        Notification n = notificationsById.get(id);
        if (n != null) {
            notificationsById.put(id, n.withRead(true));
        }
    }

    public Optional<Notification> getNotificationById(String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(notificationsById.get(id));
    }

    public List<Notification> getAllNotifications() {
        return notificationsById.values().stream()
                .sorted(Comparator.comparing(Notification::timestamp).reversed())
                .toList();
    }
}
