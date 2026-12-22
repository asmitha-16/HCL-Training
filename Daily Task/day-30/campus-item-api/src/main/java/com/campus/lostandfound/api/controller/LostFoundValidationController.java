package com.campus.lostandfound.api.controller;

import com.campus.lostandfound.api.dto.ItemDtos.*;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@RestController
@RequestMapping("/api/v1")
public class LostFoundValidationController {

    private final Map<String, LostReportResponse> lostReports = new ConcurrentHashMap<>();
    private final Map<String, FoundItemResponse> foundItems = new ConcurrentHashMap<>();
    private final Set<String> approvedItems = ConcurrentHashMap.newKeySet();
    private final AtomicInteger seq = new AtomicInteger(100);

    @PostMapping("/lost-reports")
    public ResponseEntity<LostReportResponse> createLostReport(@Valid @RequestBody CreateLostReportRequest req) {
        String id = "LOST-" + seq.incrementAndGet();
        LostReportResponse res = new LostReportResponse(
                id, req.title().trim(), req.categoryCode().toUpperCase(), req.locationCode().toUpperCase(),
                req.lostDate(), req.estimatedValue(), "REPORTED", Instant.now()
        );
        lostReports.put(id, res);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(id).toUri();
        return ResponseEntity.created(location).body(res);
    }

    @PostMapping("/found-items")
    public ResponseEntity<FoundItemResponse> createFoundItem(@Valid @RequestBody CreateFoundItemRequest req) {
        String id = "FND-" + seq.incrementAndGet();
        FoundItemResponse res = new FoundItemResponse(
                id, req.title().trim(), req.categoryCode().toUpperCase(), req.locationCode().toUpperCase(),
                req.foundDate(), req.foundDate().plusDays(60), req.custodyLockerId().toUpperCase(),
                "IN_CUSTODY", Instant.now()
        );
        foundItems.put(id, res);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(id).toUri();
        return ResponseEntity.created(location).body(res);
    }

    @PostMapping("/found-items/{foundId}/claims")
    public ResponseEntity<ClaimResponse> submitClaim(
            @PathVariable String foundId,
            @Valid @RequestBody SubmitClaimRequest req
    ) {
        if (!foundItems.containsKey(foundId)) {
            throw new NoSuchElementException("Found item not found: " + foundId);
        }
        if (approvedItems.contains(foundId)) {
            throw new IllegalStateException("FR6 Violation: Found item already has an approved claim: " + foundId);
        }
        String claimId = "CLM-" + seq.incrementAndGet();
        ClaimResponse res = new ClaimResponse(claimId, foundId, req.claimantUserId(), "PENDING_VERIFICATION", Instant.now());
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath().path("/api/v1/claims/{id}").buildAndExpand(claimId).toUri();
        return ResponseEntity.created(location).body(res);
    }

    @GetMapping("/lost-reports/{id}")
    public ResponseEntity<LostReportResponse> getLostReport(@PathVariable String id) {
        LostReportResponse found = lostReports.get(id);
        if (found == null) throw new NoSuchElementException("Lost report not found: " + id);
        return ResponseEntity.ok(found);
    }
}
