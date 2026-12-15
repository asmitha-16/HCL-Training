package com.campus.notificationlab;

import com.campus.notificationlab.config.AlertAuditRecorder;
import com.campus.notificationlab.config.AppConfig;
import com.campus.notificationlab.scope.PrototypeClaimTicket;
import com.campus.notificationlab.scope.SingletonMetricsRegistry;
import com.campus.notificationlab.service.CampusNotificationService;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import static org.junit.jupiter.api.Assertions.*;

class NotificationLabTest {

    @Test
    void constructorInjectionSelectsPrimaryEmailAndQualifierSms() {
        try (AnnotationConfigApplicationContext ctx = new AnnotationConfigApplicationContext(AppConfig.class)) {
            CampusNotificationService svc = ctx.getBean(CampusNotificationService.class);
            assertEquals("EMAIL", svc.getDefaultSender().channel());
            assertEquals("SMS", svc.getUrgentSmsSender().channel());

            String emailOut = svc.sendMatchAlert("kavya@campus.edu", "Fossil Wallet");
            String smsOut = svc.sendHandoverReadySms("9876500003", "CLM-3004");
            assertTrue(emailOut.startsWith("[EMAIL -> kavya@campus.edu]"));
            assertTrue(smsOut.startsWith("[SMS -> 9876500003]"));

            AlertAuditRecorder recorder = ctx.getBean(AlertAuditRecorder.class);
            assertEquals(2, recorder.getDispatchedCount());
        }
    }

    @Test
    void singletonSharesInstanceWhilePrototypeCreatesDistinctIdentityHashes() {
        try (AnnotationConfigApplicationContext ctx = new AnnotationConfigApplicationContext(AppConfig.class)) {
            SingletonMetricsRegistry s1 = ctx.getBean(SingletonMetricsRegistry.class);
            SingletonMetricsRegistry s2 = ctx.getBean(SingletonMetricsRegistry.class);
            assertSame(s1, s2);
            assertEquals(System.identityHashCode(s1), System.identityHashCode(s2));

            PrototypeClaimTicket p1 = ctx.getBean(PrototypeClaimTicket.class);
            PrototypeClaimTicket p2 = ctx.getBean(PrototypeClaimTicket.class);
            assertNotSame(p1, p2);
            assertNotEquals(System.identityHashCode(p1), System.identityHashCode(p2));
        }
    }
}
