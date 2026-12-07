package com.campus.lostandfound.service;

import com.campus.lostandfound.constant.Constants;
import com.campus.lostandfound.exception.BusinessRuleViolationException;
import com.campus.lostandfound.exception.ItemAlreadyClaimedException;
import com.campus.lostandfound.exception.ItemNotFoundException;
import com.campus.lostandfound.exception.VerificationFailedException;
import com.campus.lostandfound.model.Claim;
import com.campus.lostandfound.model.FoundItem;
import com.campus.lostandfound.model.LostItem;
import com.campus.lostandfound.model.role.Admin;
import com.campus.lostandfound.model.role.SecurityDesk;
import com.campus.lostandfound.model.role.Staff;
import com.campus.lostandfound.model.role.Student;
import com.campus.lostandfound.store.CampusDataStore;
import com.campus.lostandfound.strategy.MatchResult;
import com.campus.lostandfound.strategy.MatchScoringStrategy;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * Core business service implementing FR1 through FR8, enforcing business rules:
 * - BR-1: Atomic Anti-Duplicate Claim Lock (FR6)
 * - BR-2: Incident Date & Valuation Bounds Validation (FR1/FR2)
 * - BR-3: Anti-Fraud Secret Challenge Quiz Verification (FR4/FR6)
 * Day 14: All reports & match pipelines rewritten with Streams + Collectors (no external mutation).
 * Day 15: All find-by-id lookups return Optional; all dates & timezone conversions use java.time.
 * Day 16: Async parallel match availability checks & resilient bulk notifications via CompletableFuture.
 */
public class LostAndFoundService {

    private static final ZoneId IST_ZONE = ZoneId.of("Asia/Kolkata");
    private static final DateTimeFormatter AUDIT_TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss z");

    private final CampusDataStore dataStore;
    private final AtomicInteger lostIdCounter = new AtomicInteger(1008);
    private final AtomicInteger foundIdCounter = new AtomicInteger(2008);
    private final AtomicInteger claimIdCounter = new AtomicInteger(3001);
    private final ExecutorService asyncExecutor = Executors.newFixedThreadPool(
            Math.max(2, Runtime.getRuntime().availableProcessors()),
            runnable -> {
                Thread t = new Thread(runnable, "campus-async-worker");
                t.setDaemon(true);
                return t;
            }
    );

    public LostAndFoundService(CampusDataStore dataStore) {
        this.dataStore = dataStore;
        initializeSampleData();
    }

    /**
     * Seeds the system with the 1-week preloaded sample data in arrays.
     */
    public void initializeSampleData() {
        // 1. Seed Sample Users
        for (String[] u : Constants.SAMPLE_USERS_DATA) {
            String role = u[4];
            if ("STUDENT".equalsIgnoreCase(role)) {
                dataStore.registerUser(new Student(u[0], u[1], u[2], u[3], "555-0100", "7376231CD108", u[5], 3));
            } else if ("STAFF".equalsIgnoreCase(role)) {
                dataStore.registerUser(new Staff(u[0], u[1], u[2], u[3], "555-0200", "EMP-902", u[5], "Assistant Professor"));
            } else if ("SECURITY_DESK".equalsIgnoreCase(role)) {
                dataStore.registerUser(new SecurityDesk(u[0], u[1], u[2], u[3], "555-0300", "SEC-BDG-42", u[5]));
            } else if ("ADMIN".equalsIgnoreCase(role)) {
                dataStore.registerUser(new Admin(u[0], u[1], u[2], u[3], "555-0400", u[5], 5));
            }
        }

        // 2. Seed Sample Lost Items (List)
        for (String[] row : Constants.SAMPLE_LOST_ITEMS_DATA) {
            LostItem item = new LostItem(
                    row[0], row[1], row[2], row[3],
                    LocalDate.parse(row[4]), row[5], row[6], row[7],
                    Double.parseDouble(row[8]), row[9]
            );
            dataStore.addLostItem(item);
        }

        // 3. Seed Sample Found Items (Set)
        for (String[] row : Constants.SAMPLE_FOUND_ITEMS_DATA) {
            FoundItem item = new FoundItem(
                    row[0], row[1], row[2], row[3],
                    LocalDate.parse(row[4]), row[5], row[6], row[7]
            );
            item.setStatus(row[8]);
            dataStore.addFoundItem(item);
        }

        // 4. Seed an active claim into Queue for FOUND-2004
        Claim sampleClaim = new Claim(
                "CLM-3000", "FOUND-2004", "kavya_student",
                "College ID card #7376231CD108 inside photo slot",
                "Lost my leather wallet during lab hours. Has my college card."
        );
        dataStore.enqueueClaim(sampleClaim);
    }

    // =========================================================================
    // Day 15: Optional find-by-id delegates
    // =========================================================================
    public Optional<LostItem> findLostItemById(String lostItemId) {
        return dataStore.findLostItemById(lostItemId);
    }

    public Optional<FoundItem> findFoundItemById(String foundItemId) {
        return dataStore.findFoundItemById(foundItemId);
    }

    public Optional<Claim> findClaimById(String claimId) {
        return dataStore.findClaimById(claimId);
    }

    // =========================================================================
    // FR1: Report Lost Item
    // =========================================================================
    public LostItem reportLostItem(String title, String category, String location, LocalDate lostDate,
                                   String brand, String color, String distinctiveFeatures,
                                   double estimatedValue, String reporterUsername) {
        LostItem.validate(title, category, location, lostDate, estimatedValue);

        String id = "LOST-" + lostIdCounter.getAndIncrement();
        LostItem item = new LostItem(id, title, category, location, lostDate, brand, color,
                distinctiveFeatures, estimatedValue, reporterUsername);

        dataStore.addLostItem(item);
        return item;
    }

    // =========================================================================
    // FR2: Log Found Item
    // =========================================================================
    public FoundItem logFoundItem(String title, String category, String location, LocalDate foundDate,
                                  String lockerNumber, String secretFeature, String finderUsername) {
        FoundItem.validate(title, category, location, foundDate, lockerNumber);

        String id = "FOUND-" + foundIdCounter.getAndIncrement();
        FoundItem item = new FoundItem(id, title, category, location, foundDate, lockerNumber,
                secretFeature, finderUsername);

        dataStore.addFoundItem(item);
        return item;
    }

    // =========================================================================
    // FR3: Match Suggestion Engine (Strategy Pattern + Streams)
    // =========================================================================
    public List<MatchResult> findMatches(String lostItemId, MatchScoringStrategy strategy) {
        LostItem lostItem = dataStore.findLostItemById(lostItemId)
                .orElseThrow(() -> new ItemNotFoundException("Lost item report not found with ID: " + lostItemId));

        List<MatchResult> matches = dataStore.getFoundItems().stream()
                .filter(foundItem -> !Constants.STATUS_HANDED_OVER.equals(foundItem.getStatus())
                        && !Constants.STATUS_BATCHED_FOR_DONATION.equals(foundItem.getStatus()))
                .map(foundItem -> new MatchResult(foundItem, strategy.calculateScore(lostItem, foundItem), strategy.getStrategyName()))
                .filter(result -> result.getScore() >= Constants.MIN_SIMILARITY_MATCH_SCORE)
                .sorted(Comparator.comparingDouble(MatchResult::getScore).reversed())
                .collect(Collectors.toList());

        if (!matches.isEmpty()) {
            lostItem.setStatus(Constants.STATUS_MATCHED);
        }

        return matches;
    }

    // =========================================================================
    // FR4: Submit Ownership Claim with Anti-Fraud Quiz Answer
    // =========================================================================
    public Claim submitClaim(String foundItemId, String claimantUsername,
                             String quizAnswerSecret, String proofDescription) {
        FoundItem item = dataStore.findFoundItemById(foundItemId)
                .orElseThrow(() -> new ItemNotFoundException("Found item not found with ID: " + foundItemId));

        if (item.isLockedForClaims()) {
            throw new ItemAlreadyClaimedException(foundItemId,
                    "Item " + foundItemId + " is currently in status '" + item.getStatus()
                            + "' and is not open for new claims.");
        }

        Claim.validate(foundItemId, claimantUsername, quizAnswerSecret);

        String claimId = "CLM-" + claimIdCounter.getAndIncrement();
        Claim claim = new Claim(claimId, foundItemId, claimantUsername, quizAnswerSecret, proofDescription);

        dataStore.enqueueClaim(claim);
        item.setStatus(Constants.STATUS_CLAIM_PENDING);

        return claim;
    }

    // =========================================================================
    // FR6: Approve Claim with Atomic Concurrency Guard & Anti-Fraud Verification
    // =========================================================================
    public synchronized Claim approveClaim(String claimId, String reviewerUsername, String remarks) {
        Claim claim = dataStore.findClaimById(claimId)
                .orElseThrow(() -> new ItemNotFoundException("Claim record not found with ID: " + claimId));

        FoundItem item = dataStore.findFoundItemById(claim.getFoundItemId())
                .orElseThrow(() -> new ItemNotFoundException("Found item referenced by claim was not found: " + claim.getFoundItemId()));

        if (item.isLockedForClaims() || item.getApprovedClaimId() != null) {
            throw new ItemAlreadyClaimedException(item.getId(),
                    "Business Rule Violation [BR-01-LOCK]: Found item " + item.getId()
                            + " has already been approved for claim (" + item.getApprovedClaimId()
                            + "). Multiple approved claims on the same item are strictly prohibited.");
        }

        if (!isQuizAnswerSufficientlyMatched(claim.getQuizAnswerSecret(), item.getSecretIdentificationFeature())) {
            claim.setStatus(Constants.STATUS_CLAIM_REJECTED);
            claim.setReviewedBy(reviewerUsername);
            claim.setReviewRemarks("Rejected: Verification quiz failed. Answer did not match secret feature.");
            claim.setReviewedDate(LocalDate.now());
            throw new VerificationFailedException(
                    "Business Rule Violation [BR-03-VERIFICATION]: Anti-fraud verification challenge failed! "
                            + "Claimant's answer did not match confidential custody records.");
        }

        claim.setStatus(Constants.STATUS_CLAIM_APPROVED);
        claim.setReviewedBy(reviewerUsername);
        claim.setReviewRemarks(remarks != null ? remarks : "Approved by security desk officer.");
        claim.setReviewedDate(LocalDate.now());

        item.setStatus(Constants.STATUS_CLAIM_APPROVED);
        item.setApprovedClaimId(claim.getId());

        return claim;
    }

    private boolean isQuizAnswerSufficientlyMatched(String claimantAnswer, String secretFeature) {
        if (claimantAnswer == null || secretFeature == null) return false;
        String sec = secretFeature.toLowerCase();
        return Arrays.stream(claimantAnswer.toLowerCase().split("\\W+"))
                .anyMatch(word -> word.length() > 3 && sec.contains(word));
    }

    // =========================================================================
    // FR5: Physical Handover & Custody Signature
    // =========================================================================
    public synchronized FoundItem recordHandover(String foundItemId, String recipientName,
                                                 String photoIdNumber, String officerUsername) {
        FoundItem item = dataStore.findFoundItemById(foundItemId)
                .orElseThrow(() -> new ItemNotFoundException("Found item not found with ID: " + foundItemId));

        if (!Constants.STATUS_CLAIM_APPROVED.equals(item.getStatus())) {
            throw new BusinessRuleViolationException("BR-05-HANDOVER",
                    "Cannot execute physical handover: Item " + foundItemId
                            + " must have an APPROVED claim first. Current status: " + item.getStatus());
        }

        if (photoIdNumber == null || photoIdNumber.trim().isEmpty()) {
            throw new BusinessRuleViolationException("BR-05-HANDOVER",
                    "Recipient physical photo ID verification number is mandatory for custody release.");
        }

        item.setStatus(Constants.STATUS_HANDED_OVER);
        return item;
    }

    // =========================================================================
    // FR7: Scan 60-Day Expiry & Donation Batch (Streams, no mutation inside stream)
    // =========================================================================
    public List<FoundItem> scanAndBatchExpiredItems() {
        List<FoundItem> expiredCandidates = dataStore.getFoundItems().stream()
                .filter(item -> Constants.STATUS_IN_CUSTODY.equals(item.getStatus()) && item.isExpired())
                .collect(Collectors.toList());

        for (FoundItem item : expiredCandidates) {
            item.setStatus(Constants.STATUS_BATCHED_FOR_DONATION);
        }
        return expiredCandidates;
    }

    public long getDaysUntilExpiry(String foundItemId, LocalDate referenceDate) {
        FoundItem item = dataStore.findFoundItemById(foundItemId)
                .orElseThrow(() -> new ItemNotFoundException("Found item not found with ID: " + foundItemId));
        LocalDate effectiveDate = referenceDate != null ? referenceDate : LocalDate.now();
        return ChronoUnit.DAYS.between(effectiveDate, item.getExpiryDate());
    }

    public String formatTimestampInIstAndUtc(LocalDateTime localDateTime) {
        ZonedDateTime ist = localDateTime.atZone(IST_ZONE);
        ZonedDateTime utc = ist.withZoneSameInstant(ZoneOffset.UTC);
        return ist.format(AUDIT_TIME_FMT) + " | " + utc.format(AUDIT_TIME_FMT);
    }

    // =========================================================================
    // FR8: Real-Time Recovery Rate & Stream-Based Reports (Collectors API)
    // =========================================================================
    public AnalyticsReport generateAnalyticsReport() {
        int totalFound = dataStore.getFoundItems().size();
        int totalLost = dataStore.getLostItems().size();

        Map<String, Long> countsByStatus = dataStore.getFoundItems().stream()
                .collect(Collectors.groupingBy(FoundItem::getStatus, Collectors.counting()));

        int handedOver = countsByStatus.getOrDefault(Constants.STATUS_HANDED_OVER, 0L).intValue();
        int inCustody = countsByStatus.getOrDefault(Constants.STATUS_IN_CUSTODY, 0L).intValue();
        int claimsApproved = countsByStatus.getOrDefault(Constants.STATUS_CLAIM_APPROVED, 0L).intValue();
        int batchedDonated = countsByStatus.getOrDefault(Constants.STATUS_BATCHED_FOR_DONATION, 0L).intValue();

        int highValueItems = (int) dataStore.getLostItems().stream()
                .filter(LostItem::isHighValue)
                .count();

        double recoveryRate = totalFound == 0 ? 0.0 : ((double) handedOver / totalFound) * 100.0;
        int pendingClaimsCount = dataStore.getPendingClaims().size();

        return new AnalyticsReport(totalLost, totalFound, inCustody, claimsApproved,
                handedOver, batchedDonated, pendingClaimsCount, highValueItems, recoveryRate);
    }

    public Map<String, Long> getLostItemsCountByCategory() {
        return dataStore.getLostItems().stream()
                .collect(Collectors.groupingBy(LostItem::getCategory, TreeMap::new, Collectors.counting()));
    }

    public Map<String, Long> getFoundItemsCountByLocation() {
        return dataStore.getFoundItems().stream()
                .collect(Collectors.groupingBy(FoundItem::getLocation, TreeMap::new, Collectors.counting()));
    }

    public Map<Boolean, List<FoundItem>> partitionFoundItemsByResolution() {
        return dataStore.getFoundItems().stream()
                .collect(Collectors.partitioningBy(item ->
                        Constants.STATUS_HANDED_OVER.equals(item.getStatus())
                                || Constants.STATUS_BATCHED_FOR_DONATION.equals(item.getStatus())));
    }

    public DoubleSummaryStatistics getLostItemValuationStatistics() {
        return dataStore.getLostItems().stream()
                .collect(Collectors.summarizingDouble(LostItem::getEstimatedValue));
    }

    public List<Map.Entry<String, Long>> getTopReporters(int limit) {
        return dataStore.getLostItems().stream()
                .collect(Collectors.groupingBy(LostItem::getReporterUsername, Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(Math.max(0, limit))
                .collect(Collectors.toList());
    }

    public String getJoinedActiveCategories() {
        return dataStore.getFoundItems().stream()
                .map(FoundItem::getCategory)
                .distinct()
                .sorted()
                .collect(Collectors.joining(", "));
    }

    public Map<String, String> getFoundItemTitleLookup() {
        return dataStore.getFoundItems().stream()
                .collect(Collectors.toMap(
                        FoundItem::getId,
                        FoundItem::getTitle,
                        (existing, replacement) -> existing,
                        LinkedHashMap::new
                ));
    }

    public CampusDataStore getDataStore() {
        return dataStore;
    }

    // =========================================================================
    // Day 16: CompletableFuture Async Parallel Match Check & Bulk Notifications
    // =========================================================================
    public CompletableFuture<List<MatchResult>> findMatchesAsync(String lostItemId, MatchScoringStrategy strategy) {
        return CompletableFuture
                .supplyAsync(() -> findMatches(lostItemId, strategy), asyncExecutor)
                .exceptionally(ex -> List.of());
    }

    public CompletableFuture<Map<String, List<MatchResult>>> checkParallelAvailabilityAsync(
            List<String> lostItemIds, MatchScoringStrategy strategy) {
        if (lostItemIds == null || lostItemIds.isEmpty()) {
            return CompletableFuture.completedFuture(Map.of());
        }

        List<CompletableFuture<Map.Entry<String, List<MatchResult>>>> tasks = lostItemIds.stream()
                .map(id -> CompletableFuture
                        .supplyAsync(() -> Map.entry(id, findMatches(id, strategy)), asyncExecutor)
                        .exceptionally(ex -> Map.entry(id, List.of())))
                .toList();

        return CompletableFuture.allOf(tasks.toArray(new CompletableFuture[0]))
                .thenApply(ignored -> tasks.stream()
                        .map(CompletableFuture::join)
                        .collect(Collectors.toMap(
                                Map.Entry::getKey,
                                Map.Entry::getValue,
                                (a, b) -> a,
                                LinkedHashMap::new
                        )));
    }

    public CompletableFuture<List<NotificationDispatchResult>> sendBulkNotificationsAsync(
            List<String> recipients, String subject, String bodyTemplate) {
        if (recipients == null || recipients.isEmpty()) {
            return CompletableFuture.completedFuture(List.of());
        }

        List<CompletableFuture<NotificationDispatchResult>> futures = recipients.stream()
                .map(recipient -> CompletableFuture
                        .supplyAsync(() -> dispatchSingleNotification(recipient, subject, bodyTemplate), asyncExecutor)
                        .thenApply(res -> new NotificationDispatchResult(
                                res.recipient(), res.delivered(), res.summary() + " [Verified]"))
                        .exceptionally(ex -> {
                            Throwable root = ex instanceof CompletionException && ex.getCause() != null ? ex.getCause() : ex;
                            return new NotificationDispatchResult(recipient, false, "Recovered fallback: " + root.getMessage());
                        }))
                .toList();

        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .thenApply(ignored -> futures.stream().map(CompletableFuture::join).toList());
    }

    private NotificationDispatchResult dispatchSingleNotification(String recipient, String subject, String body) {
        if (recipient == null || recipient.isBlank() || "invalid_channel".equalsIgnoreCase(recipient.trim())) {
            throw new IllegalArgumentException("Invalid notification recipient: " + recipient);
        }
        return new NotificationDispatchResult(recipient.trim(), true, "Sent '" + subject + "' -> " + body);
    }

    public record NotificationDispatchResult(String recipient, boolean delivered, String summary) {}

    /**
     * Immutable DTO representing FR8 recovery telemetry.
     */
    public static class AnalyticsReport {
        public final int totalLostReports;
        public final int totalFoundItems;
        public final int itemsInCustody;
        public final int claimsApproved;
        public final int itemsHandedOver;
        public final int itemsBatchedForDonation;
        public final int pendingClaimsInQueue;
        public final int highValueItemsReported;
        public final double recoveryRatePercentage;

        public AnalyticsReport(int totalLostReports, int totalFoundItems, int itemsInCustody,
                               int claimsApproved, int itemsHandedOver, int itemsBatchedForDonation,
                               int pendingClaimsInQueue, int highValueItemsReported,
                               double recoveryRatePercentage) {
            this.totalLostReports = totalLostReports;
            this.totalFoundItems = totalFoundItems;
            this.itemsInCustody = itemsInCustody;
            this.claimsApproved = claimsApproved;
            this.itemsHandedOver = itemsHandedOver;
            this.itemsBatchedForDonation = itemsBatchedForDonation;
            this.pendingClaimsInQueue = pendingClaimsInQueue;
            this.highValueItemsReported = highValueItemsReported;
            this.recoveryRatePercentage = recoveryRatePercentage;
        }
    }
}
