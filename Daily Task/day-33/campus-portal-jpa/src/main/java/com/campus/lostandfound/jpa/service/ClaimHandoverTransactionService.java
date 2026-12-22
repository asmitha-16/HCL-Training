package com.campus.lostandfound.jpa.service;

import com.campus.lostandfound.jpa.entity.ClaimEntity;
import com.campus.lostandfound.jpa.entity.FoundItemEntity;
import com.campus.lostandfound.jpa.entity.HandoverEntity;
import com.campus.lostandfound.jpa.repository.ClaimRepository;
import com.campus.lostandfound.jpa.repository.FoundItemRepository;
import com.campus.lostandfound.jpa.repository.HandoverRepository;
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
public class ClaimHandoverTransactionService {

    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;

    private final FoundItemRepository foundRepo;
    private final ClaimRepository claimRepo;
    private final HandoverRepository handoverRepo;

    public ClaimHandoverTransactionService(FoundItemRepository foundRepo,
                                           ClaimRepository claimRepo,
                                           HandoverRepository handoverRepo) {
        this.foundRepo = foundRepo;
        this.claimRepo = claimRepo;
        this.handoverRepo = handoverRepo;
    }

    /** NFR-04: Enforces default page size 20 and hard max 100 with JOIN FETCH N+1 prevention. */
    @Transactional(readOnly = true)
    public Page<FoundItemEntity> listFoundItemsPaginated(int page, Integer size) {
        int safeSize = (size == null || size <= 0) ? DEFAULT_PAGE_SIZE : Math.min(size, MAX_PAGE_SIZE);
        Pageable pageable = PageRequest.of(Math.max(0, page), safeSize, Sort.by("foundDate").descending());
        return foundRepo.findAllWithDetails(pageable);
    }

    /**
     * FR6 + NFR-05: Approves a claim inside an ACID transaction with pessimistic row lock
     * and @Version optimistic concurrency guard, automatically rejecting competing claims.
     */
    @Transactional(rollbackFor = Exception.class)
    public ClaimEntity approveClaimSafely(String claimId, String officerId) {
        ClaimEntity claim = claimRepo.findById(claimId)
                .orElseThrow(() -> new NoSuchElementException("Claim not found: " + claimId));

        FoundItemEntity item = foundRepo.findByIdForUpdate(claim.getFoundItem().getFoundId())
                .orElseThrow(() -> new NoSuchElementException("Found item not found"));

        if (claimRepo.existsByFoundItem_FoundIdAndStatusIn(item.getFoundId(), List.of("APPROVED", "HANDED_OVER"))) {
            throw new IllegalStateException("FR6 Violation: Item " + item.getFoundId() + " already has an approved claim");
        }
        if (!"PENDING_VERIFICATION".equals(claim.getStatus())) {
            throw new IllegalStateException("Claim is no longer pending: " + claim.getStatus());
        }

        claim.setStatus("APPROVED");
        claim.setReviewedByOfficerId(officerId);
        claimRepo.saveAndFlush(claim);

        item.setStatus("CLAIM_APPROVED");
        foundRepo.saveAndFlush(item);

        // Auto-reject competing claims for the same found item
        List<ClaimEntity> competitors = claimRepo.findByFoundItem_FoundIdAndStatus(item.getFoundId(), "PENDING_VERIFICATION");
        for (ClaimEntity other : competitors) {
            if (!other.getClaimId().equals(claimId)) {
                other.setStatus("REJECTED_ALREADY_CLAIMED");
                other.setReviewedByOfficerId(officerId);
                claimRepo.save(other);
            }
        }
        return claim;
    }

    /**
     * FR5 + NFR-05: Multi-table atomic handover across handover, claim, and found_item.
     * Any failure triggers complete rollback across all three tables.
     */
    @Transactional(rollbackFor = Exception.class)
    public HandoverEntity recordHandover(String claimId, String officerId, String govIdNo, boolean simulateFailure) {
        ClaimEntity claim = claimRepo.findById(claimId)
                .orElseThrow(() -> new NoSuchElementException("Claim not found: " + claimId));
        if (!"APPROVED".equals(claim.getStatus())) {
            throw new IllegalStateException("Only APPROVED claims can be handed over");
        }
        FoundItemEntity item = foundRepo.findByIdForUpdate(claim.getFoundItem().getFoundId()).orElseThrow();

        String handoverId = "HND-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        HandoverEntity handover = handoverRepo.saveAndFlush(
                new HandoverEntity(handoverId, claim, item, officerId, govIdNo)
        );
        claim.setStatus("HANDED_OVER");
        claimRepo.saveAndFlush(claim);

        item.setStatus("HANDED_OVER");
        foundRepo.saveAndFlush(item);

        if (simulateFailure) {
            throw new IllegalStateException("Simulated custody signature device error — rolling back handover!");
        }
        return handover;
    }
}
