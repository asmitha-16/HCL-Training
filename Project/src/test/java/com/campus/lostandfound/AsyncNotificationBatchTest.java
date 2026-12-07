package com.campus.lostandfound;

import com.campus.lostandfound.item.factory.ItemFactory;
import com.campus.lostandfound.item.matching.service.MatchingEngineService;
import com.campus.lostandfound.item.model.FoundItem;
import com.campus.lostandfound.item.model.LostReport;
import com.campus.lostandfound.notification.service.NotificationService;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class AsyncNotificationBatchTest {

    public static void run() throws Exception {
        System.out.println("--- Running AsyncNotificationBatchTest (Day 16: CompletableFuture.allOf + exceptionally) ---");

        NotificationService notificationService = new NotificationService();
        MatchingEngineService matchingEngine = new MatchingEngineService(notificationService);

        List<NotificationService.BulkNotificationOutcome> outcomes = notificationService
                .sendBulkNotificationsAsync(List.of(
                        new NotificationService.BulkNotificationRequest("USR-STU-01", "Match Alert", "Found laptop in Library", "MATCH_SUGGESTION", "SUGG-1"),
                        new NotificationService.BulkNotificationRequest("   ", "Invalid User", "Should fail safely", "MATCH_SUGGESTION", "SUGG-2"),
                        new NotificationService.BulkNotificationRequest("USR-SEC-01", "Custody Alert", "New claim queued", "CLAIM_UPDATE", "CLM-1")
                ))
                .get(5, TimeUnit.SECONDS);

        assert outcomes.size() == 3 : "Expected 3 notification outcomes";
        assert outcomes.get(0).delivered() : "Expected first notification delivered";
        assert !outcomes.get(1).delivered() && outcomes.get(1).statusMessage().startsWith("FAILED_RECOVERED")
                : "Expected blank recipient to be recovered via exceptionally";
        assert outcomes.get(2).delivered() : "Expected third notification delivered";

        LocalDate today = LocalDate.now();
        FoundItem found = ItemFactory.createFoundItem(new ItemFactory.CreateFoundItemCommand(
                "Apple MacBook Air M2", "Found in Library", "ELECTRONICS", "LOC-LIB-02",
                today, "Apple", "Space Gray", "BIN-A1", "USR-SEC-01", "SECURITY_DESK", null, null, false, null));

        LostReport r1 = ItemFactory.createLostReport(new ItemFactory.CreateLostReportCommand(
                "MacBook Air M2", "Lost in Library", "ELECTRONICS", "LOC-LIB-02",
                today.minusDays(1), "Apple", "Space Gray", "Docker sticker", "555-0100", "a@campus.edu", "USR-1", "Student A"));

        LostReport r2 = ItemFactory.createLostReport(new ItemFactory.CreateLostReportCommand(
                "Leather Wallet", "Lost in Cafeteria", "ID_CARDS", "LOC-STU-01",
                today.minusDays(1), "Fossil", "Brown", "ID card", "555-0200", "b@campus.edu", "USR-2", "Student B"));

        MatchingEngineService.BatchMatchSummary summary = matchingEngine
                .findMatchesAcrossReportsAsync(List.of(r1, r2), List.of(found), 0.50)
                .get(5, TimeUnit.SECONDS);

        assert summary.reportsProcessed() == 2 : "Expected 2 reports processed";
        assert summary.totalMatchesFound() >= 1 : "Expected at least 1 match across batch";

        System.out.println("  [PASS] AsyncNotificationBatchTest: Bulk CompletableFuture.allOf, exceptionally recovery, and batch matching verified.");
    }
}
