package com.campus.lostandfound.item.controller;

import com.campus.lostandfound.item.dto.ItemServiceDtos.*;
import com.campus.lostandfound.item.service.ItemDomainService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@Tag(name = "M2 & M3 — Lost/Found Intake & Matching", description = "Service 1 REST API (FR1, FR2, FR3, FR7, NFR-04, NFR-13, NFR-P1, NFR-P2)")
@RestController
@RequestMapping("/api/v1")
public class ItemController {

    private final ItemDomainService service;

    public ItemController(ItemDomainService service) {
        this.service = service;
    }

    @Operation(summary = "List campus item categories")
    @ApiResponse(responseCode = "200", description = "Categories retrieved")
    @GetMapping("/categories")
    public ResponseEntity<List<CategoryResponse>> listCategories() {
        return ResponseEntity.ok(service.listCategories());
    }

    @Operation(summary = "List campus locations and custody desks")
    @ApiResponse(responseCode = "200", description = "Locations retrieved")
    @GetMapping("/locations")
    public ResponseEntity<List<LocationResponse>> listLocations() {
        return ResponseEntity.ok(service.listLocations());
    }

    @Operation(summary = "List paginated lost reports (FR1, NFR-04)")
    @ApiResponse(responseCode = "200", description = "Paginated lost reports retrieved")
    @GetMapping(value = "/lost-reports", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<Page<LostReportResponse>> listLost(
            @Parameter(description = "Zero-based page index", example = "0") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size (default 20, max 100)", example = "20") @RequestParam(required = false) Integer size
    ) {
        return ResponseEntity.ok(service.listLost(page, size));
    }

    @Operation(summary = "Get lost report by ID (FR1)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lost report found"),
            @ApiResponse(responseCode = "404", description = "Lost report not found",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping(value = "/lost-reports/{id}", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<LostReportResponse> getLost(@PathVariable String id) {
        return ResponseEntity.ok(service.getLost(id));
    }

    @Operation(summary = "Report a lost item (FR1)")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Lost report created with Location header"),
            @ApiResponse(responseCode = "400", description = "Validation failed",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Referenced category or location not found",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping(value = "/lost-reports", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<LostReportResponse> createLost(@Valid @RequestBody CreateLostReportRequest request) {
        LostReportResponse created = service.createLost(request);
        URI loc = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(loc).body(created);
    }

    @Operation(summary = "Partially update a lost report (FR1)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lost report updated"),
            @ApiResponse(responseCode = "400", description = "Validation failed",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Lost report not found",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PatchMapping("/lost-reports/{id}")
    public ResponseEntity<LostReportResponse> patchLost(
            @PathVariable String id,
            @Valid @RequestBody PatchLostReportRequest req
    ) {
        return ResponseEntity.ok(service.patchLost(id, req));
    }

    @Operation(summary = "Delete a lost report (FR1)")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Lost report deleted"),
            @ApiResponse(responseCode = "404", description = "Lost report not found",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    @DeleteMapping("/lost-reports/{id}")
    public ResponseEntity<Void> deleteLost(@PathVariable String id) {
        service.deleteLost(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get ranked match suggestions < 1s (FR3, NFR-P2)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ranked match suggestions computed"),
            @ApiResponse(responseCode = "404", description = "Lost report not found",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping(value = "/lost-reports/{id}/matches", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<MatchResultsPayload> getMatches(
            @PathVariable String id,
            @Parameter(description = "Minimum similarity score threshold (0.0–1.0)", example = "0.30")
            @RequestParam(defaultValue = "0.30") double minScore
    ) {
        return ResponseEntity.ok(service.matchLostReport(id, minScore));
    }

    @Operation(summary = "List paginated found items with NFR-P1 photo masking (FR2, NFR-04)")
    @ApiResponse(responseCode = "200", description = "Paginated found items retrieved")
    @GetMapping(value = "/found-items", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<Page<FoundItemResponse>> listFound(
            @Parameter(description = "Zero-based page index", example = "0") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size (default 20, max 100)", example = "20") @RequestParam(required = false) Integer size,
            @RequestHeader(value = "X-Campus-Role", defaultValue = "STUDENT") String role
    ) {
        return ResponseEntity.ok(service.listFound(page, size, isSecurity(role)));
    }

    @Operation(summary = "Get found item by ID with NFR-P1 masking")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Found item retrieved"),
            @ApiResponse(responseCode = "404", description = "Found item not found",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping(value = "/found-items/{id}", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<FoundItemResponse> getFound(
            @PathVariable String id,
            @RequestHeader(value = "X-Campus-Role", defaultValue = "STUDENT") String role
    ) {
        return ResponseEntity.ok(service.getFound(id, isSecurity(role)));
    }

    @Operation(summary = "Log found item with custody locker and 60-day expiry (FR2, FR7)")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Found item created with Location header"),
            @ApiResponse(responseCode = "400", description = "Validation failed",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Referenced category or location not found",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping(value = "/found-items", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<FoundItemResponse> createFound(
            @Valid @RequestBody CreateFoundItemRequest request,
            @RequestHeader(value = "X-Campus-Role", defaultValue = "SECURITY_DESK") String role
    ) {
        FoundItemResponse created = service.createFound(request, isSecurity(role));
        URI loc = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(loc).body(created);
    }

    @Operation(summary = "Partially update found item custody locker or status (FR2)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Found item updated"),
            @ApiResponse(responseCode = "400", description = "Validation failed",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Found item not found",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Invalid state transition",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PatchMapping("/found-items/{id}")
    public ResponseEntity<FoundItemResponse> patchFound(
            @PathVariable String id,
            @Valid @RequestBody PatchFoundItemRequest req,
            @RequestHeader(value = "X-Campus-Role", defaultValue = "SECURITY_DESK") String role
    ) {
        return ResponseEntity.ok(service.patchFound(id, req, isSecurity(role)));
    }

    @Operation(summary = "Flag 60-day unclaimed items for donation (FR7)")
    @ApiResponse(responseCode = "200", description = "Expired items flagged for donation")
    @PostMapping("/expiry-batches")
    public ResponseEntity<List<FoundItemResponse>> triggerExpiry(
            @Parameter(description = "Cutoff date (defaults to today)", example = "2027-03-01")
            @RequestParam(required = false) LocalDate asOfDate
    ) {
        return ResponseEntity.ok(service.flagExpiredItems(asOfDate == null ? LocalDate.now() : asOfDate));
    }

    private boolean isSecurity(String role) {
        return "SECURITY_DESK".equalsIgnoreCase(role) || "ADMIN".equalsIgnoreCase(role);
    }
}
