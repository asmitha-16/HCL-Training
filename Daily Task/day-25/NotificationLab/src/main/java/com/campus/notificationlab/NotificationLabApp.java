package com.campus.notificationlab;

import com.campus.notificationlab.config.AppConfig;
import com.campus.notificationlab.scope.PrototypeClaimTicket;
import com.campus.notificationlab.scope.SingletonMetricsRegistry;
import com.campus.notificationlab.service.CampusNotificationService;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

/**
 * Day 25 — Spring Core Concepts Runner:
 * Demonstrates IoC ApplicationContext, constructor injection (@Primary & @Qualifier),
 * @Bean vs @Component/@Service, singleton vs prototype identity hash codes,
 * and @PostConstruct / @PreDestroy lifecycle hooks.
 */
public class NotificationLabApp {

    public static void main(String[] args) {
        System.out.println("=== 1. Booting Spring IoC ApplicationContext ===");
        try (AnnotationConfigApplicationContext ctx = new AnnotationConfigApplicationContext(AppConfig.class)) {

            System.out.println("\n=== 2. Constructor Injection (@Primary Email vs @Qualifier SMS) ===");
            CampusNotificationService service = ctx.getBean(CampusNotificationService.class);
            service.sendMatchAlert("asmitha@campus.edu", "MacBook Air M2 (FOUND-2001)");
            service.sendHandoverReadySms("+91-9876500001", "CLM-3001");

            System.out.println("\n=== 3. Bean Scopes: Singleton vs Prototype (Identity Hash Codes) ===");
            SingletonMetricsRegistry s1 = ctx.getBean(SingletonMetricsRegistry.class);
            SingletonMetricsRegistry s2 = ctx.getBean(SingletonMetricsRegistry.class);
            System.out.printf("Singleton s1 idHash=%d | s2 idHash=%d | sameInstance=%s%n",
                    s1.identityHash(), s2.identityHash(), (s1 == s2));

            PrototypeClaimTicket p1 = ctx.getBean(PrototypeClaimTicket.class);
            PrototypeClaimTicket p2 = ctx.getBean(PrototypeClaimTicket.class);
            System.out.printf("Prototype p1 (%s) idHash=%d | p2 (%s) idHash=%d | sameInstance=%s%n",
                    p1.getTicketCode(), p1.identityHash(),
                    p2.getTicketCode(), p2.identityHash(),
                    (p1 == p2));

            System.out.println("\n=== 4. Closing ApplicationContext (@PreDestroy Lifecycle Hooks) ===");
        }
    }
}
