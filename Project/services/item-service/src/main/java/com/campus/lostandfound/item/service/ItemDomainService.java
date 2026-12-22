package com.campus.lostandfound.item.service;

import com.campus.lostandfound.item.dto.ItemServiceDtos.*;
import com.campus.lostandfound.item.entity.*;
import com.campus.lostandfound.item.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class ItemDomainService {

    private final LostReportRepository lostRepo;
    private final FoundItemRepository foundRepo;
    private final CategoryRepository categoryRepo;
    private final LocationRepository locationRepo;
    private final int defaultPageSize;
    private final int maxPageSize;

    public ItemDomainService(LostReportRepository lostRepo, FoundItemRepository foundRepo,
                             CategoryRepository categoryRepo, LocationRepository locationRepo,
                             @Value("${campus.item.default-page-size:20}") int defaultPageSize,
                             @Value("${campus.item.max-page-size:100}") int maxPageSize) {
        this.lostRepo = lostRepo;
        this.foundRepo = foundRepo;
        this.categoryRepo = categoryRepo;
        this.locationRepo = locationRepo;
        this.defaultPageSize = defaultPageSize;
        this.maxPageSize = maxPageSize;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> listCategories() {
        return categoryRepo.findAll(Sort.by("categoryCode").ascending()).stream()
                .map(c -> new CategoryResponse(c.getCategoryCode(), c.getDisplayName(), c.getDefaultExpiryDays()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<LocationResponse> listLocations() {
        return locationRepo.findAll(Sort.by("locationCode").ascending()).stream()
                .map(l -> new LocationResponse(l.getLocationCode(), l.getBuildingName(), l.getFloorOrZone(), l.getCustodyDeskRef()))
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<LostReportResponse> listLost(int page, Integer size) {
        Pageable pageable = PageRequest.of(Math.max(0, page), clampSize(size), Sort.by("lostDate").descending());
        return lostRepo.findAllWithDetails(pageable).map(this::toLostResponse);
    }

    @Transactional(readOnly = true)
    public LostReportResponse getLost(String id) {
        return toLostResponse(lostRepo.findByIdWithDetails(id)
                .orElseThrow(() -> new NoSuchElementException("Lost report not found: " + id)));
    }

    @Transactional(rollbackFor = Exception.class)
    public LostReportResponse createLost(CreateLostReportRequest req) {
        CategoryEntity cat = categoryRepo.findByCategoryCodeIgnoreCase(req.categoryCode())
                .orElseThrow(() -> new NoSuchElementException("Category not found: " + req.categoryCode()));
        LocationEntity loc = locationRepo.findByLocationCodeIgnoreCase(req.locationCode())
                .orElseThrow(() -> new NoSuchElementException("Location not found: " + req.locationCode()));

        String id = "LOST-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        LostReportEntity saved = lostRepo.save(new LostReportEntity(
                id, req.reporterUserId().trim(), cat, loc, req.title().trim(), req.description().trim(),
                req.lostDate(), req.estimatedValue()
        ));
        return toLostResponse(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public LostReportResponse patchLost(String id, PatchLostReportRequest req) {
        LostReportEntity e = lostRepo.findByIdWithDetails(id)
                .orElseThrow(() -> new NoSuchElementException("Lost report not found: " + id));
        if (req.title() != null) e.setTitle(req.title().trim());
        if (req.description() != null) e.setDescription(req.description().trim());
        if (req.status() != null) e.setStatus(req.status().trim().toUpperCase());
        return toLostResponse(lostRepo.save(e));
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteLost(String id) {
        LostReportEntity e = lostRepo.findByIdWithDetails(id)
                .orElseThrow(() -> new NoSuchElementException("Lost report not found: " + id));
        lostRepo.delete(e);
    }

    @Transactional(readOnly = true)
    public Page<FoundItemResponse> listFound(int page, Integer size, boolean isSecurity) {
        Pageable pageable = PageRequest.of(Math.max(0, page), clampSize(size), Sort.by("foundDate").descending());
        return foundRepo.findAllWithDetails(pageable).map(f -> toFoundResponse(f, isSecurity));
    }

    @Transactional(readOnly = true)
    public FoundItemResponse getFound(String id, boolean isSecurity) {
        return toFoundResponse(foundRepo.findByIdWithDetails(id)
                .orElseThrow(() -> new NoSuchElementException("Found item not found: " + id)), isSecurity);
    }

    @Transactional(rollbackFor = Exception.class)
    public FoundItemResponse createFound(CreateFoundItemRequest req, boolean isSecurity) {
        CategoryEntity cat = categoryRepo.findByCategoryCodeIgnoreCase(req.categoryCode())
                .orElseThrow(() -> new NoSuchElementException("Category not found: " + req.categoryCode()));
        LocationEntity loc = locationRepo.findByLocationCodeIgnoreCase(req.locationCode())
                .orElseThrow(() -> new NoSuchElementException("Location not found: " + req.locationCode()));

        String id = "FND-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String rawPhoto = (req.originalPhotoUrl() == null || req.originalPhotoUrl().isBlank())
                ? "https://campus.local/photos/raw/" + id + ".png" : req.originalPhotoUrl().trim();
        String maskedPhoto = "https://campus.local/photos/masked/" + id + ".png";

        FoundItemEntity saved = foundRepo.save(new FoundItemEntity(
                id, req.finderUserId().trim(), cat, loc, req.title().trim(), req.description().trim(),
                req.foundDate(), req.custodyLockerId().trim().toUpperCase(), req.secretVerificationHint().trim(),
                rawPhoto, maskedPhoto
        ));
        return toFoundResponse(saved, isSecurity);
    }

    @Transactional(rollbackFor = Exception.class)
    public FoundItemResponse patchFound(String id, PatchFoundItemRequest req, boolean isSecurity) {
        FoundItemEntity f = foundRepo.findByIdWithDetails(id)
                .orElseThrow(() -> new NoSuchElementException("Found item not found: " + id));
        if ("HANDED_OVER".equalsIgnoreCase(f.getStatus()) && req.status() != null
                && !"HANDED_OVER".equalsIgnoreCase(req.status())) {
            throw new IllegalStateException("Cannot revert a handed-over item: " + id);
        }
        if (req.description() != null) f.setDescription(req.description().trim());
        if (req.custodyLockerId() != null) f.setCustodyLockerId(req.custodyLockerId().trim().toUpperCase());
        if (req.status() != null) f.setStatus(req.status().trim().toUpperCase());
        return toFoundResponse(foundRepo.save(f), isSecurity);
    }

    @Transactional(readOnly = true)
    public MatchResultsPayload matchLostReport(String lostId, double minScore) {
        long t0 = System.currentTimeMillis();
        LostReportEntity lost = lostRepo.findByIdWithDetails(lostId)
                .orElseThrow(() -> new NoSuchElementException("Lost report not found: " + lostId));

        List<MatchSuggestionResponse> matches = foundRepo.findAllWithDetailsList().stream()
                .map(found -> score(lost, found))
                .filter(m -> m.overallScore() >= minScore)
                .sorted(Comparator.comparingDouble(MatchSuggestionResponse::overallScore).reversed())
                .toList();

        return new MatchResultsPayload(lostId, System.currentTimeMillis() - t0, matches);
    }

    @Transactional(rollbackFor = Exception.class)
    public List<FoundItemResponse> flagExpiredItems(LocalDate asOfDate) {
        List<FoundItemEntity> expiring = foundRepo.findExpiringUnclaimed(asOfDate);
        expiring.forEach(item -> item.setStatus("EXPIRED_FOR_DONATION"));
        foundRepo.saveAll(expiring);
        return expiring.stream().map(f -> toFoundResponse(f, true)).toList();
    }

    private MatchSuggestionResponse score(LostReportEntity lost, FoundItemEntity found) {
        double catScore = lost.getCategory().getCategoryCode().equalsIgnoreCase(found.getCategory().getCategoryCode()) ? 0.35 : 0.0;
        double locScore = lost.getLocation().getLocationCode().equalsIgnoreCase(found.getLocation().getLocationCode()) ? 0.25 : 0.05;
        long days = Math.abs(ChronoUnit.DAYS.between(lost.getLostDate(), found.getFoundDate()));
        double dateScore = days <= 2 ? 0.20 : (days <= 7 ? 0.10 : 0.02);
        Set<String> tokens = new HashSet<>(Arrays.asList(lost.getTitle().toLowerCase().split("\\s+")));
        boolean kw = Arrays.stream(found.getTitle().toLowerCase().split("\\s+"))
                .anyMatch(t -> t.length() > 3 && tokens.contains(t));
        double kwScore = kw ? 0.20 : 0.0;
        double total = Math.round((catScore + locScore + dateScore + kwScore) * 100.0) / 100.0;
        String tier = total >= 0.75 ? "HIGH" : (total >= 0.45 ? "MEDIUM" : "LOW");
        return new MatchSuggestionResponse(lost.getLostId(), found.getFoundId(), found.getTitle(), total, tier,
                "Cat=" + catScore + ", Loc=" + locScore + ", Date=" + dateScore + ", KW=" + kwScore);
    }

    private int clampSize(Integer size) {
        return (size == null || size <= 0) ? defaultPageSize : Math.min(size, maxPageSize);
    }

    private LostReportResponse toLostResponse(LostReportEntity e) {
        return new LostReportResponse(
                e.getLostId(), e.getReporterUserId(), e.getCategory().getCategoryCode(),
                e.getLocation().getLocationCode(), e.getTitle(), e.getDescription(),
                e.getLostDate(), e.getEstimatedValue(), e.getStatus(), e.getCreatedAt()
        );
    }

    private FoundItemResponse toFoundResponse(FoundItemEntity f, boolean isSecurity) {
        return new FoundItemResponse(
                f.getFoundId(), f.getCategory().getCategoryCode(), f.getLocation().getLocationCode(),
                f.getTitle(), f.getDescription(), f.getFoundDate(), f.getExpiryDate(),
                f.getCustodyLockerId(), isSecurity ? f.getOriginalPhotoUrl() : f.getMaskedPhotoUrl(),
                !isSecurity, f.getStatus(), f.getCreatedAt()
        );
    }
}
