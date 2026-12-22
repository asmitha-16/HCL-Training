package com.campus.lostandfound.api.controller;

import com.campus.lostandfound.api.dto.CampusOpenApiDtos.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class CampusPortalOpenApiController {

    @Tag(name = "M2 · Lost & Found Intake", description = "FR1 Lost reports and FR2 Found item custody endpoints")
    @Operation(summary = "List lost item reports (FR1)")
    @ApiResponse(responseCode = "200", description = "Paginated lost reports retrieved")
    @GetMapping("/lost-reports")
    public ResponseEntity<List<LostReportResponse>> listLostReports() {
        return ResponseEntity.ok(List.of(
                new LostReportResponse("LOST-101", "ELECTRONICS", "LOC-LIB-01", "MacBook Air 13 Space Gray", "REPORTED", Instant.now())
        ));
    }

    @Tag(name = "M2 · Lost & Found Intake")
    @Operation(summary = "Report a lost item (FR1)")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Lost report created with Location header"),
            @ApiResponse(responseCode = "400", description = "Validation error",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping("/lost-reports")
    public ResponseEntity<LostReportResponse> createLostReport(@Valid @RequestBody CreateLostReportRequest req) {
        LostReportResponse res = new LostReportResponse("LOST-102", req.categoryCode(), req.locationCode(), req.title(), "REPORTED", Instant.now());
        URI loc = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(res.id()).toUri();
        return ResponseEntity.created(loc).body(res);
    }

    @Tag(name = "M2 · Lost & Found Intake")
    @Operation(summary = "Log a found item with 60-day expiry & NFR-P1 privacy masking (FR2, FR7)")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Found item stored in custody locker"),
            @ApiResponse(responseCode = "400", description = "Validation error",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping("/found-items")
    public ResponseEntity<FoundItemResponse> createFoundItem(@Valid @RequestBody CreateFoundItemRequest req) {
        FoundItemResponse res = new FoundItemResponse("FND-201", req.categoryCode(), req.custodyLockerId(),
                "https://campus.local/photos/masked/fnd-201.png", true, req.foundDate().plusDays(60), "IN_CUSTODY");
        URI loc = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(res.id()).toUri();
        return ResponseEntity.created(loc).body(res);
    }

    @Tag(name = "M3 · Matching Engine", description = "FR3 Multi-factor similarity matching (< 1s NFR-P2)")
    @Operation(summary = "Get ranked match suggestions for a lost report (FR3, NFR-P2)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ranked match results returned in < 1000 ms"),
            @ApiResponse(responseCode = "404", description = "Lost report not found",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/lost-reports/{id}/matches")
    public ResponseEntity<List<MatchResultResponse>> getMatches(
            @Parameter(description = "Lost report ID", example = "LOST-101") @PathVariable String id
    ) {
        return ResponseEntity.ok(List.of(
                new MatchResultResponse("FND-201", 0.94, "HIGH", "Exact category, location, and date match")
        ));
    }

    @Tag(name = "M4 · Claims & Handover", description = "FR4 Claims, FR5 Security Handover, FR6 Duplicate Guard")
    @Operation(summary = "Submit ownership claim answering verification questions (FR4)")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Claim registered with PENDING_VERIFICATION status"),
            @ApiResponse(responseCode = "409", description = "Item already claimed or handed over",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping("/found-items/{id}/claims")
    public ResponseEntity<ClaimResponse> submitClaim(
            @Parameter(description = "Found item ID", example = "FND-201") @PathVariable String id,
            @Valid @RequestBody SubmitClaimRequest req
    ) {
        ClaimResponse res = new ClaimResponse("CLM-301", id, "PENDING_VERIFICATION", Instant.now());
        URI loc = ServletUriComponentsBuilder.fromCurrentContextPath().path("/api/v1/claims/{cid}").buildAndExpand(res.claimId()).toUri();
        return ResponseEntity.created(loc).body(res);
    }

    @Tag(name = "M4 · Claims & Handover")
    @Operation(summary = "Approve or reject a claim with FR6 anti-duplicate guard")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Claim decision recorded"),
            @ApiResponse(responseCode = "403", description = "Security Desk role required"),
            @ApiResponse(responseCode = "409", description = "FR6 conflict: item already has an approved claim",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PatchMapping("/claims/{claimId}")
    public ResponseEntity<ClaimResponse> reviewClaim(@PathVariable String claimId, @Valid @RequestBody ReviewClaimRequest req) {
        return ResponseEntity.ok(new ClaimResponse(claimId, "FND-201", req.status(), Instant.now()));
    }

    @Tag(name = "M4 · Claims & Handover")
    @Operation(summary = "Record verified physical handover at Security Desk (FR5)")
    @ApiResponse(responseCode = "201", description = "Handover recorded and item marked HANDED_OVER")
    @PostMapping("/handovers")
    public ResponseEntity<HandoverResponse> recordHandover(@Valid @RequestBody CreateHandoverRequest req) {
        HandoverResponse res = new HandoverResponse("HND-401", req.claimId(), "HANDED_OVER", Instant.now());
        URI loc = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(res.handoverId()).toUri();
        return ResponseEntity.created(loc).body(res);
    }

    @Tag(name = "M5 · Expiry & Analytics", description = "FR7 60-Day Expiry Batches and FR8 Admin Recovery KPIs")
    @Operation(summary = "Create 60-day unclaimed item donation batch (FR7)")
    @ApiResponse(responseCode = "201", description = "Donation manifest generated")
    @PostMapping("/expiry-batches")
    public ResponseEntity<ExpiryBatchResponse> triggerExpiryBatch() {
        ExpiryBatchResponse res = new ExpiryBatchResponse("BATCH-2026-12-15", 1, List.of("FND-099"));
        URI loc = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(res.batchId()).toUri();
        return ResponseEntity.created(loc).body(res);
    }

    @Tag(name = "M5 · Expiry & Analytics")
    @Operation(summary = "Retrieve admin recovery rate statistics (FR8)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Recovery KPIs returned"),
            @ApiResponse(responseCode = "403", description = "Admin role required")
    })
    @GetMapping("/analytics/recovery-rate")
    public ResponseEntity<RecoveryRateResponse> getRecoveryRate() {
        return ResponseEntity.ok(new RecoveryRateResponse(33, 20, 60.61));
    }
}
