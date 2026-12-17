package com.campus.lostandfound.claim.controller;

import com.campus.lostandfound.claim.dto.ClaimDtos.*;
import com.campus.lostandfound.claim.service.ClaimHandoverService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/v1")
public class ClaimHandoverController {

    private final ClaimHandoverService service;

    public ClaimHandoverController(ClaimHandoverService service) {
        this.service = service;
    }

    @PostMapping("/found-items/{foundId}/claims")
    public ResponseEntity<ClaimResponse> submitClaim(
            @PathVariable String foundId,
            @Valid @RequestBody SubmitClaimRequest request
    ) {
        ClaimResponse created = service.submitClaim(foundId, request);
        URI loc = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/v1/claims/{id}")
                .buildAndExpand(created.claimId())
                .toUri();
        return ResponseEntity.created(loc).body(created);
    }

    @GetMapping("/claims")
    public ResponseEntity<Page<ClaimResponse>> listClaims(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(required = false) Integer size
    ) {
        return ResponseEntity.ok(service.listClaims(status, page, size));
    }

    @PatchMapping("/claims/{claimId}")
    public ResponseEntity<ClaimResponse> reviewClaim(
            @PathVariable String claimId,
            @Valid @RequestBody ReviewClaimRequest request
    ) {
        return ResponseEntity.ok(service.reviewClaim(claimId, request));
    }

    @PostMapping("/handovers")
    public ResponseEntity<HandoverResponse> recordHandover(@Valid @RequestBody RecordHandoverRequest request) {
        HandoverResponse created = service.recordHandover(request);
        URI loc = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.handoverId())
                .toUri();
        return ResponseEntity.created(loc).body(created);
    }

    @GetMapping("/analytics/recovery-rate")
    public ResponseEntity<RecoveryMetricsResponse> getRecoveryMetrics() {
        return ResponseEntity.ok(service.getRecoveryMetrics());
    }
}
