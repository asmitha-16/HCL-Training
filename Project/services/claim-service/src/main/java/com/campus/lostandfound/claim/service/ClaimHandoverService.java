package com.campus.lostandfound.claim.service;

import com.campus.lostandfound.claim.client.ItemServiceClient;
import com.campus.lostandfound.claim.dto.ClaimDtos.*;
import com.campus.lostandfound.claim.model.ClaimEntity;
import com.campus.lostandfound.claim.model.HandoverEntity;
import com.campus.lostandfound.claim.repository.ClaimRepository;
import com.campus.lostandfound.claim.repository.HandoverRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class ClaimHandoverService {

    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;

    private final ClaimRepository claimRepository;
    private final HandoverRepository handoverRepository;
    private final ItemServiceClient itemClient;

    public ClaimHandoverService(ClaimRepository claimRepository,
                                HandoverRepository handoverRepository,
                                ItemServiceClient itemClient) {
        this.claimRepository = claimRepository;
        this.handoverRepository = handoverRepository;
        this.itemClient = itemClient;
    }

    @Transactional(rollbackFor = Exception.class)
    public ClaimResponse submitClaim(String foundId, SubmitClaimRequest req) {
        ItemServiceClient.ItemSummary item = itemClient.getFoundItemSummary(foundId)
                .orElseThrow(() -> new NoSuchElementException("Found item not found: " + foundId));

        if ("CLAIM_APPROVED".equals(item.status()) || "HANDED_OVER".equals(item.status())) {
            throw new IllegalStateException("Found item is already claimed or handed over: " + foundId);
        }

        String claimId = "CLM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        ClaimEntity saved = claimRepository.save(new ClaimEntity(
                claimId, foundId, req.lostReportId(), req.claimantUserId(), req.verificationAnswer()
        ));
        itemClient.updateItemStatus(foundId, "CLAIM_PENDING");
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public Page<ClaimResponse> listClaims(String status, int page, Integer size) {
        int safeSize = (size == null || size <= 0) ? DEFAULT_PAGE_SIZE : Math.min(size, MAX_PAGE_SIZE);
        Pageable pageable = PageRequest.of(Math.max(0, page), safeSize, Sort.by("submittedAt").descending());
        Page<ClaimEntity> entities = (status != null && !status.isBlank())
                ? claimRepository.findByStatusIgnoreCase(status, pageable)
                : claimRepository.findAll(pageable);
        return entities.map(this::toResponse);
    }

    /**
     * FR6 + NFR-05: Synchronized & transactional claim review preventing multiple approved claims per item.
     */
    @Transactional(rollbackFor = Exception.class)
    public synchronized ClaimResponse reviewClaim(String claimId, ReviewClaimRequest req) {
        ClaimEntity claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new NoSuchElementException("Claim not found: " + claimId));

        if (!"PENDING_VERIFICATION".equals(claim.getStatus())) {
            throw new IllegalStateException("Claim already reviewed: " + claim.getStatus());
        }

        if ("APPROVED".equalsIgnoreCase(req.status())) {
            if (claimRepository.existsByFoundIdAndStatusIn(claim.getFoundId(), List.of("APPROVED", "HANDED_OVER"))) {
                throw new IllegalStateException("FR6 Guard: Found item " + claim.getFoundId() + " already has an approved claim");
            }
            claim.setStatus("APPROVED");
            claim.setReviewedByOfficerId(req.officerId());
            claim.setReviewRemarks(req.reviewRemarks());
            claimRepository.saveAndFlush(claim);

            for (ClaimEntity competitor : claimRepository.findByFoundIdAndStatus(claim.getFoundId(), "PENDING_VERIFICATION")) {
                if (!competitor.getClaimId().equals(claimId)) {
                    competitor.setStatus("REJECTED_ALREADY_CLAIMED");
                    competitor.setReviewedByOfficerId(req.officerId());
                    competitor.setReviewRemarks("Auto-rejected under FR6 due to approved claim " + claimId);
                    claimRepository.save(competitor);
                }
            }
            itemClient.updateItemStatus(claim.getFoundId(), "CLAIM_APPROVED");
        } else {
            claim.setStatus("REJECTED");
            claim.setReviewedByOfficerId(req.officerId());
            claim.setReviewRemarks(req.reviewRemarks());
            claimRepository.saveAndFlush(claim);
        }
        return toResponse(claim);
    }

    @Transactional(rollbackFor = Exception.class)
    public HandoverResponse recordHandover(RecordHandoverRequest req) {
        ClaimEntity claim = claimRepository.findById(req.claimId())
                .orElseThrow(() -> new NoSuchElementException("Claim not found: " + req.claimId()));
        if (!"APPROVED".equals(claim.getStatus())) {
            throw new IllegalStateException("FR5 Guard: Only APPROVED claims can be handed over");
        }

        String handoverId = "HND-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String recipientName = (req.recipientName() == null || req.recipientName().isBlank())
                ? claim.getClaimantUserId() : req.recipientName().trim();
        String sigHash = (req.signatureHash() == null || req.signatureHash().isBlank())
                ? "SIG-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase() : req.signatureHash().trim();
        HandoverEntity saved = handoverRepository.save(new HandoverEntity(
                handoverId, claim.getClaimId(), claim.getFoundId(),
                req.officerUserId(), recipientName, req.recipientGovIdNo(), sigHash, req.lockerReleased()
        ));
        claim.setStatus("HANDED_OVER");
        claimRepository.save(claim);
        itemClient.updateItemStatus(claim.getFoundId(), "HANDED_OVER");

        return new HandoverResponse(
                saved.getHandoverId(), saved.getClaimId(), saved.getFoundId(),
                saved.getOfficerUserId(), saved.getLockerReleased(), saved.getHandoverTimestamp()
        );
    }

    @Transactional(readOnly = true)
    public RecoveryMetricsResponse getRecoveryMetrics() {
        long totalFound = itemClient.countTotalFoundItems();
        long totalClaims = claimRepository.count();
        long approved = claimRepository.countByStatus("APPROVED") + claimRepository.countByStatus("HANDED_OVER");
        long handovers = handoverRepository.count();
        double rate = totalFound == 0 ? 0.0 : Math.round((handovers * 10000.0) / totalFound) / 100.0;
        return new RecoveryMetricsResponse(totalFound, totalClaims, approved, handovers, rate);
    }

    private ClaimResponse toResponse(ClaimEntity c) {
        return new ClaimResponse(
                c.getClaimId(), c.getFoundId(), c.getLostId(), c.getClaimantUserId(),
                c.getStatus(), c.getReviewRemarks(), c.getSubmittedAt()
        );
    }
}
