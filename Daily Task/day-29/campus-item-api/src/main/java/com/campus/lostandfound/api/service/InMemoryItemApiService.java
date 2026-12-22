package com.campus.lostandfound.api.service;

import com.campus.lostandfound.api.dto.ItemDtos.*;
import com.campus.lostandfound.api.mapper.ItemDtoMapper;
import com.campus.lostandfound.api.model.FoundItemEntity;
import com.campus.lostandfound.api.model.LostReportEntity;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class InMemoryItemApiService {

    private static final int EXPIRY_DAYS = 60;

    private final Map<String, LostReportEntity> lostReports = new ConcurrentHashMap<>();
    private final Map<String, FoundItemEntity> foundItems = new ConcurrentHashMap<>();
    private final Map<String, CategoryResponse> categories = new LinkedHashMap<>();
    private final Map<String, LocationResponse> locations = new LinkedHashMap<>();
    private final Map<String, ClaimResponse> claims = new ConcurrentHashMap<>();
    private final Set<String> itemsWithActiveClaims = ConcurrentHashMap.newKeySet();

    private final AtomicInteger lostSeq = new AtomicInteger(100);
    private final AtomicInteger foundSeq = new AtomicInteger(200);
    private final AtomicInteger claimSeq = new AtomicInteger(300);
    private final ItemDtoMapper mapper;

    public InMemoryItemApiService(ItemDtoMapper mapper) {
        this.mapper = mapper;
        seed();
    }

    private void seed() {
        categories.put("ELECTRONICS", new CategoryResponse("ELECTRONICS", "Electronics & Gadgets", 60,
                List.of("What is the device brand/model?", "Describe any sticker or scratch on the chassis.")));
        categories.put("ID_CARDS_WALLETS", new CategoryResponse("ID_CARDS_WALLETS", "ID Cards & Wallets", 60,
                List.of("What cards are inside?", "What is the student ID suffix?")));
        categories.put("KEYS", new CategoryResponse("KEYS", "Keys & Lanyards", 60,
                List.of("How many keys are on the ring?", "What color is the lanyard?")));

        locations.put("LOC-LIB-01", new LocationResponse("LOC-LIB-01", "Main Library", "2nd Floor Reading Carrels", "Security Desk North"));
        locations.put("LOC-SCI-03", new LocationResponse("LOC-SCI-03", "Science Hall", "Auditorium B", "Security Desk Central"));
        locations.put("LOC-GYM-01", new LocationResponse("LOC-GYM-01", "Sports Complex", "Main Locker Corridor", "Security Desk South"));

        LostReportEntity l1 = new LostReportEntity(
                "LOST-101", "USR-STU-01", "ELECTRONICS", "LOC-LIB-01",
                "MacBook Air 13 Space Gray", "Left near window carrel #14 with GitHub sticker",
                LocalDate.now().minusDays(2), "Apple", "Space Gray", new BigDecimal("999.00"),
                "REPORTED", Instant.now()
        );
        LostReportEntity l2 = new LostReportEntity(
                "LOST-102", "USR-STF-01", "KEYS", "LOC-GYM-01",
                "Honda Car Keys with Blue Lanyard", "Keychain with two brass house keys",
                LocalDate.now().minusDays(1), "Honda", "Silver", new BigDecimal("120.00"),
                "REPORTED", Instant.now()
        );
        lostReports.put(l1.getId(), l1);
        lostReports.put(l2.getId(), l2);

        FoundItemEntity f1 = new FoundItemEntity(
                "FND-201", "USR-SEC-01", "ELECTRONICS", "LOC-LIB-01",
                "Apple MacBook Air 13\"", "Found on 2nd floor reading carrel #14",
                LocalDate.now().minusDays(1), LocalDate.now().minusDays(1).plusDays(EXPIRY_DAYS),
                "LOCKER-E10", "Has GitHub Octocat sticker",
                "https://campus.local/photos/raw/fnd-201.png",
                "https://campus.local/photos/masked/fnd-201.png",
                "IN_CUSTODY", Instant.now()
        );
        FoundItemEntity f2 = new FoundItemEntity(
                "FND-202", "USR-SEC-01", "ID_CARDS_WALLETS", "LOC-SCI-03",
                "Brown Leather Wallet with Student ID", "Found near Science Hall Auditorium B",
                LocalDate.now().minusDays(3), LocalDate.now().minusDays(3).plusDays(EXPIRY_DAYS),
                "LOCKER-W04", "Contains student ID ending 4421",
                "https://campus.local/photos/raw/fnd-202.png",
                "https://campus.local/photos/masked/fnd-202.png",
                "CLAIM_PENDING", Instant.now()
        );
        foundItems.put(f1.getId(), f1);
        foundItems.put(f2.getId(), f2);
        itemsWithActiveClaims.add(f2.getId());
    }

    public List<CategoryResponse> listCategories() {
        return List.copyOf(categories.values());
    }

    public List<LocationResponse> listLocations(String building) {
        return locations.values().stream()
                .filter(l -> building == null || l.buildingName().toLowerCase().contains(building.toLowerCase()))
                .toList();
    }

    public List<LostReportResponse> searchLost(String category, String status, String location, String keyword) {
        return lostReports.values().stream()
                .filter(r -> category == null || r.getCategoryCode().equalsIgnoreCase(category))
                .filter(r -> status == null || r.getStatus().equalsIgnoreCase(status))
                .filter(r -> location == null || r.getLocationCode().equalsIgnoreCase(location))
                .filter(r -> keyword == null || r.getTitle().toLowerCase().contains(keyword.toLowerCase())
                        || r.getDescription().toLowerCase().contains(keyword.toLowerCase()))
                .sorted(Comparator.comparing(LostReportEntity::getId))
                .map(mapper::toLostResponse)
                .toList();
    }

    public List<LostReportResponse> listLostByLocation(String locationCode) {
        if (!locations.containsKey(locationCode.toUpperCase())) {
            throw new NoSuchElementException("Location not found: " + locationCode);
        }
        return searchLost(null, null, locationCode, null);
    }

    public LostReportResponse getLostById(String id) {
        LostReportEntity e = lostReports.get(id);
        if (e == null) throw new NoSuchElementException("Lost report not found: " + id);
        return mapper.toLostResponse(e);
    }

    public LostReportResponse createLost(CreateLostReportRequest req) {
        if (req.title() == null || req.title().isBlank()) {
            throw new IllegalArgumentException("Lost report title is required");
        }
        if (req.estimatedValue() != null && req.estimatedValue().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("estimatedValue cannot be negative");
        }
        String id = "LOST-" + lostSeq.incrementAndGet();
        LostReportEntity entity = new LostReportEntity(
                id,
                req.reporterUserId() == null ? "USR-STU-01" : req.reporterUserId(),
                req.categoryCode() == null ? "ELECTRONICS" : req.categoryCode().toUpperCase(),
                req.locationCode() == null ? "LOC-LIB-01" : req.locationCode().toUpperCase(),
                req.title().trim(),
                req.description() == null ? "" : req.description().trim(),
                req.lostDate() == null ? LocalDate.now() : req.lostDate(),
                req.brand(),
                req.color(),
                req.estimatedValue() == null ? BigDecimal.ZERO : req.estimatedValue(),
                "REPORTED",
                Instant.now()
        );
        lostReports.put(id, entity);
        return mapper.toLostResponse(entity);
    }

    public LostReportResponse replaceLost(String id, UpdateLostReportRequest req) {
        LostReportEntity e = lostReports.get(id);
        if (e == null) throw new NoSuchElementException("Lost report not found: " + id);
        e.setCategoryCode(req.categoryCode());
        e.setLocationCode(req.locationCode());
        e.setTitle(req.title());
        e.setDescription(req.description());
        e.setLostDate(req.lostDate());
        e.setBrand(req.brand());
        e.setColor(req.color());
        e.setEstimatedValue(req.estimatedValue());
        return mapper.toLostResponse(e);
    }

    public LostReportResponse patchLost(String id, PatchLostReportRequest req) {
        LostReportEntity e = lostReports.get(id);
        if (e == null) throw new NoSuchElementException("Lost report not found: " + id);
        if (req.title() != null && !req.title().isBlank()) e.setTitle(req.title().trim());
        if (req.description() != null) e.setDescription(req.description().trim());
        if (req.locationCode() != null && !req.locationCode().isBlank()) e.setLocationCode(req.locationCode().toUpperCase());
        if (req.status() != null && !req.status().isBlank()) e.setStatus(req.status().toUpperCase());
        return mapper.toLostResponse(e);
    }

    public void deleteLost(String id) {
        if (lostReports.remove(id) == null) {
            throw new NoSuchElementException("Lost report not found: " + id);
        }
    }

    public MatchResultsResponse findMatchesForLost(String lostId, double minScore) {
        long t0 = System.currentTimeMillis();
        LostReportEntity lost = lostReports.get(lostId);
        if (lost == null) throw new NoSuchElementException("Lost report not found: " + lostId);

        List<MatchSuggestionResponse> results = foundItems.values().stream()
                .map(found -> scoreMatch(lost, found))
                .filter(m -> m.overallScore() >= minScore)
                .sorted(Comparator.comparingDouble(MatchSuggestionResponse::overallScore).reversed())
                .toList();

        long elapsed = System.currentTimeMillis() - t0;
        return new MatchResultsResponse(lostId, elapsed, results);
    }

    private MatchSuggestionResponse scoreMatch(LostReportEntity lost, FoundItemEntity found) {
        double catScore = lost.getCategoryCode().equalsIgnoreCase(found.getCategoryCode()) ? 0.35 : 0.0;
        double locScore = lost.getLocationCode().equalsIgnoreCase(found.getLocationCode()) ? 0.25 : 0.05;
        long daysDiff = Math.abs(ChronoUnit.DAYS.between(lost.getLostDate(), found.getFoundDate()));
        double dateScore = daysDiff <= 2 ? 0.20 : (daysDiff <= 7 ? 0.10 : 0.02);
        double kwScore = sharesKeyword(lost.getTitle(), found.getTitle()) ? 0.20 : 0.0;
        double total = Math.round((catScore + locScore + dateScore + kwScore) * 100.0) / 100.0;
        String confidence = total >= 0.75 ? "HIGH" : (total >= 0.45 ? "MEDIUM" : "LOW");
        return new MatchSuggestionResponse(
                lost.getId(),
                found.getId(),
                found.getTitle(),
                total,
                confidence,
                "Category=" + catScore + ", Location=" + locScore + ", Date=" + dateScore + ", Keywords=" + kwScore
        );
    }

    private boolean sharesKeyword(String a, String b) {
        Set<String> tokens = new HashSet<>(Arrays.asList(a.toLowerCase().split("\\s+")));
        return Arrays.stream(b.toLowerCase().split("\\s+"))
                .anyMatch(t -> t.length() > 3 && tokens.contains(t));
    }

    public List<FoundItemResponse> searchFound(String category, String status, String location, String keyword, boolean isSecurity) {
        return foundItems.values().stream()
                .filter(f -> category == null || f.getCategoryCode().equalsIgnoreCase(category))
                .filter(f -> status == null || f.getStatus().equalsIgnoreCase(status))
                .filter(f -> location == null || f.getLocationCode().equalsIgnoreCase(location))
                .filter(f -> keyword == null || f.getTitle().toLowerCase().contains(keyword.toLowerCase()))
                .sorted(Comparator.comparing(FoundItemEntity::getId))
                .map(f -> mapper.toFoundResponse(f, isSecurity))
                .toList();
    }

    public List<FoundItemResponse> listFoundByCategory(String categoryCode, boolean isSecurity) {
        if (!categories.containsKey(categoryCode.toUpperCase())) {
            throw new NoSuchElementException("Category not found: " + categoryCode);
        }
        return searchFound(categoryCode, null, null, null, isSecurity);
    }

    public FoundItemResponse getFoundById(String id, boolean isSecurity) {
        FoundItemEntity f = foundItems.get(id);
        if (f == null) throw new NoSuchElementException("Found item not found: " + id);
        return mapper.toFoundResponse(f, isSecurity);
    }

    public FoundItemResponse createFound(CreateFoundItemRequest req, boolean isSecurity) {
        if (req.title() == null || req.title().isBlank()) {
            throw new IllegalArgumentException("Found item title is required");
        }
        LocalDate foundDate = req.foundDate() == null ? LocalDate.now() : req.foundDate();
        String id = "FND-" + foundSeq.incrementAndGet();
        FoundItemEntity f = new FoundItemEntity(
                id,
                req.finderUserId() == null ? "USR-SEC-01" : req.finderUserId(),
                req.categoryCode() == null ? "ELECTRONICS" : req.categoryCode().toUpperCase(),
                req.locationCode() == null ? "LOC-LIB-01" : req.locationCode().toUpperCase(),
                req.title().trim(),
                req.description() == null ? "" : req.description().trim(),
                foundDate,
                foundDate.plusDays(EXPIRY_DAYS),
                req.custodyLockerId() == null ? "LOCKER-SEC-01" : req.custodyLockerId(),
                req.secretVerificationHint() == null ? "Verify with security" : req.secretVerificationHint(),
                req.originalPhotoUrl() == null ? "https://campus.local/photos/raw/" + id + ".png" : req.originalPhotoUrl(),
                "https://campus.local/photos/masked/" + id + ".png",
                "IN_CUSTODY",
                Instant.now()
        );
        foundItems.put(id, f);
        return mapper.toFoundResponse(f, isSecurity);
    }

    public FoundItemResponse replaceFound(String id, UpdateFoundItemRequest req, boolean isSecurity) {
        FoundItemEntity f = foundItems.get(id);
        if (f == null) throw new NoSuchElementException("Found item not found: " + id);
        f.setCategoryCode(req.categoryCode());
        f.setLocationCode(req.locationCode());
        f.setTitle(req.title());
        f.setDescription(req.description());
        f.setCustodyLockerId(req.custodyLockerId());
        if (req.status() != null) f.setStatus(req.status().toUpperCase());
        return mapper.toFoundResponse(f, isSecurity);
    }

    public FoundItemResponse patchFound(String id, PatchFoundItemRequest req, boolean isSecurity) {
        FoundItemEntity f = foundItems.get(id);
        if (f == null) throw new NoSuchElementException("Found item not found: " + id);
        if (req.description() != null) f.setDescription(req.description().trim());
        if (req.custodyLockerId() != null && !req.custodyLockerId().isBlank()) {
            f.setCustodyLockerId(req.custodyLockerId().trim());
        }
        if (req.status() != null && !req.status().isBlank()) {
            f.setStatus(req.status().toUpperCase());
        }
        return mapper.toFoundResponse(f, isSecurity);
    }

    public void deleteFound(String id) {
        if (!foundItems.containsKey(id)) {
            throw new NoSuchElementException("Found item not found: " + id);
        }
        if (itemsWithActiveClaims.contains(id)) {
            throw new IllegalStateException("Cannot delete found item with active claims: " + id);
        }
        foundItems.remove(id);
    }

    public ClaimResponse submitClaimForFoundItem(String foundId, SubmitClaimRequest req) {
        FoundItemEntity found = foundItems.get(foundId);
        if (found == null) throw new NoSuchElementException("Found item not found: " + foundId);
        if ("HANDED_OVER".equalsIgnoreCase(found.getStatus()) || "CLAIM_APPROVED".equalsIgnoreCase(found.getStatus())) {
            throw new IllegalStateException("Found item is no longer available for claims: " + foundId);
        }
        if (req.verificationAnswer() == null || req.verificationAnswer().isBlank()) {
            throw new IllegalArgumentException("verificationAnswer is required (FR4)");
        }
        String claimId = "CLM-" + claimSeq.incrementAndGet();
        ClaimResponse claim = new ClaimResponse(
                claimId,
                foundId,
                req.lostReportId(),
                req.claimantUserId() == null ? "USR-STU-01" : req.claimantUserId(),
                "PENDING_VERIFICATION",
                Instant.now()
        );
        claims.put(claimId, claim);
        itemsWithActiveClaims.add(foundId);
        found.setStatus("CLAIM_PENDING");
        return claim;
    }
}
