package com.campus.notificationlab.scope;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Prototype-scoped Spring bean: a brand-new instance is created on every getBean() call.
 * Note: Spring invokes @PostConstruct on prototypes, but does NOT manage @PreDestroy for prototypes.
 */
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class PrototypeClaimTicket {

    private static final AtomicInteger SEQ = new AtomicInteger(100);
    private final String ticketCode = "TKT-" + SEQ.incrementAndGet();

    @PostConstruct
    public void onInit() {
        System.out.printf("[SCOPE prototype]          PrototypeClaimTicket %s created (idHash=%d)%n",
                ticketCode, System.identityHashCode(this));
    }

    public String getTicketCode() {
        return ticketCode;
    }

    public int identityHash() {
        return System.identityHashCode(this);
    }
}
