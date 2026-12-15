package com.campus.notificationlab.config;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

/**
 * Plain POJO registered explicitly via @Bean inside AppConfig (Java configuration)
 * rather than @Component classpath scanning.
 */
public class AlertAuditRecorder {

    private int dispatchedCount = 0;

    @PostConstruct
    public void init() {
        System.out.printf("[LIFECYCLE @PostConstruct] AlertAuditRecorder (@Bean) ready (idHash=%d)%n",
                System.identityHashCode(this));
    }

    public synchronized void record(String channel, String recipient) {
        dispatchedCount++;
        System.out.printf("[AUDIT @Bean] #%d channel=%s recipient=%s%n", dispatchedCount, channel, recipient);
    }

    public synchronized int getDispatchedCount() {
        return dispatchedCount;
    }

    @PreDestroy
    public void cleanup() {
        System.out.printf("[LIFECYCLE @PreDestroy]    AlertAuditRecorder (@Bean) flushed %d events%n",
                dispatchedCount);
    }
}
