package com.campus.lostandfound.claim.service;

import com.campus.lostandfound.claim.audit.AuditTrailService;
import com.campus.lostandfound.claim.model.Claim;
import com.campus.lostandfound.claim.model.Handover;
import com.campus.lostandfound.item.model.FoundItem;
import com.campus.lostandfound.item.model.LostReport;
import com.campus.lostandfound.item.service.ItemReportService;

import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Statistics and analytics service meeting FR8: Admin views recovery rate and campus operational metrics.
 * Day 14: All reports implemented with Java Streams & Collectors with zero external mutation.
 */
public class StatisticsService {

    private final ItemReportService itemService;
    private final ClaimService claimService;
    private final HandoverService handoverService;
    private final AuditTrailService auditTrail;

    public StatisticsService(ItemReportService itemService, ClaimService claimService, HandoverService handoverService, AuditTrailService auditTrail) {
        this.itemService = itemService;
        this.claimService = claimService;
        this.handoverService = handoverService;
        this.auditTrail = auditTrail;
    }

    public record RecoveryRateMetrics(
            int totalLostReports,
            int totalFoundItems,
            int totalHandovers,
            int activeClaimsPending,
            int totalApprovedClaims,
            int itemsFlaggedForDonation,
            double recoveryRatePercentage,
            double resolutionRatePercentage,
            double averageTurnaroundDays,
            Map<String, Integer> foundByCategory,
            Map<String, Integer> lostByCategory,
            Map<String, Integer> itemsByLocation,
            int totalAuditEvents
    ) {}

    public RecoveryRateMetrics calculateMetrics() {
        List<LostReport> lostReports = itemService.getAllLostReports();
        List<FoundItem> foundItems = itemService.getAllFoundItems();
        List<Claim> claims = claimService.getAllClaims();
        List<Handover> handovers = handoverService.getAllHandovers();

        int totalLost = lostReports.size();
        int totalFound = foundItems.size();
        int totalHandedOver = handovers.size();

        Map<String, Long> claimCountsByStatus = getClaimsCountByStatus();
        int pendingClaims = claimCountsByStatus.getOrDefault("PENDING_VERIFICATION", 0L).intValue();
        int approvedClaims = claimCountsByStatus.getOrDefault("APPROVED", 0L).intValue();

        int donatedItems = (int) foundItems.stream()
                .filter(f -> "EXPIRED_FOR_DONATION".equals(f.status().code()))
                .count();

        // Recovery Rate = (Total Handed Over / Total Found Items) * 100
        double recoveryRate = totalFound > 0
                ? Math.round(((double) totalHandedOver / totalFound) * 1000.0) / 10.0
                : 0.0;

        // Resolution Rate = (Total Handed Over / Total Lost Reports) * 100
        double resolutionRate = totalLost > 0
                ? Math.round(((double) totalHandedOver / totalLost) * 1000.0) / 10.0
                : 0.0;

        // Average Turnaround computed purely with Streams + summarizingDouble (zero external mutation)
        DoubleSummaryStatistics turnaroundStats = getTurnaroundStatistics();
        double avgTurnaround = turnaroundStats.getCount() > 0
                ? Math.round(turnaroundStats.getAverage() * 10.0) / 10.0
                : 1.5;

        Map<String, Integer> foundByCategory = foundItems.stream()
                .collect(Collectors.groupingBy(
                        FoundItem::categoryCode,
                        TreeMap::new,
                        Collectors.collectingAndThen(Collectors.counting(), Long::intValue)
                ));

        Map<String, Integer> lostByCategory = lostReports.stream()
                .collect(Collectors.groupingBy(
                        LostReport::categoryCode,
                        TreeMap::new,
                        Collectors.collectingAndThen(Collectors.counting(), Long::intValue)
                ));

        Map<String, Integer> itemsByLocation = foundItems.stream()
                .collect(Collectors.groupingBy(
                        FoundItem::locationId,
                        TreeMap::new,
                        Collectors.collectingAndThen(Collectors.counting(), Long::intValue)
                ));

        return new RecoveryRateMetrics(
                totalLost,
                totalFound,
                totalHandedOver,
                pendingClaims,
                approvedClaims,
                donatedItems,
                recoveryRate,
                resolutionRate,
                avgTurnaround,
                foundByCategory,
                lostByCategory,
                itemsByLocation,
                auditTrail.getAllEntries().size()
        );
    }

    public DoubleSummaryStatistics getTurnaroundStatistics() {
        ZoneId systemZone = ZoneId.systemDefault();
        return handoverService.getAllHandovers().stream()
                .flatMap(h -> itemService.getFoundItem(h.foundItemId())
                        .filter(fi -> fi.foundDate() != null)
                        .map(fi -> (double) Math.max(0L, ChronoUnit.DAYS.between(
                                fi.foundDate(),
                                h.handoverTimestamp().atZone(systemZone).toLocalDate())))
                        .stream())
                .collect(Collectors.summarizingDouble(Double::doubleValue));
    }

    public Map<String, Long> getClaimsCountByStatus() {
        return claimService.getAllClaims().stream()
                .collect(Collectors.groupingBy(Claim::status, TreeMap::new, Collectors.counting()));
    }

    public Map<Boolean, List<FoundItem>> partitionFoundItemsByResolution() {
        return itemService.getAllFoundItems().stream()
                .collect(Collectors.partitioningBy(item -> {
                    String code = item.status().code();
                    return "HANDED_OVER".equals(code) || "EXPIRED_FOR_DONATION".equals(code);
                }));
    }

    public List<Map.Entry<String, Long>> getTopCampusLocations(int limit) {
        return itemService.getAllFoundItems().stream()
                .collect(Collectors.groupingBy(FoundItem::locationId, Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(Math.max(0, limit))
                .toList();
    }

    public String getActiveCategoriesSummary() {
        return itemService.getAllFoundItems().stream()
                .map(FoundItem::categoryCode)
                .distinct()
                .sorted()
                .collect(Collectors.joining(", "));
    }

    public Map<String, String> getFoundItemTitleLookup() {
        return itemService.getAllFoundItems().stream()
                .collect(Collectors.toMap(
                        FoundItem::id,
                        FoundItem::title,
                        (existing, replacement) -> existing,
                        LinkedHashMap::new
                ));
    }
}
