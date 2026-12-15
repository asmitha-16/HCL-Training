package com.campus.notificationlab.scope;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

/**
 * Default singleton-scoped Spring bean: one shared instance per ApplicationContext.
 */
@Component
public class SingletonMetricsRegistry {

    @PostConstruct
    public void onInit() {
        System.out.printf("[SCOPE singleton]          SingletonMetricsRegistry created (idHash=%d)%n",
                System.identityHashCode(this));
    }

    public int identityHash() {
        return System.identityHashCode(this);
    }
}
