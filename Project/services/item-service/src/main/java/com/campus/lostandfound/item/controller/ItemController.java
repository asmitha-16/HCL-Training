package com.campus.lostandfound.item.controller;

import com.campus.lostandfound.item.dto.ItemServiceDtos.*;
import com.campus.lostandfound.item.service.ItemDomainService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@Tag(name = "M2 & M3 — Lost/Found Intake & Matching")
@RestController
@RequestMapping("/api/v1")
public class ItemController {

    private final ItemDomainService service;

    public ItemController(ItemDomainService service) {
        this.service = service;
    }

    @Operation(summary = "List paginated lost reports (FR1, NFR-04)")
    @GetMapping(value = "/lost-reports", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<Page<LostReportResponse>> listLost(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(required = false) Integer size
    ) {
        return ResponseEntity.ok(service.listLost(page, size));
    }

    @Operation(summary = "Get lost report by ID (FR1)")
    @GetMapping(value = "/lost-reports/{id}", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<LostReportResponse> getLost(@PathVariable String id) {
        return ResponseEntity.ok(service.getLost(id));
    }

    @Operation(summary = "Report a lost item (FR1)")
    @PostMapping(value = "/lost-reports", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<LostReportResponse> createLost(@Valid @RequestBody CreateLostReportRequest request) {
        LostReportResponse created = service.createLost(request);
        URI loc = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(loc).body(created);
    }

    @Operation(summary = "Partially update lost report (FR1)")
    @PatchMapping("/lost-reports/{id}")
    public ResponseEntity<LostReportResponse> patchLost(@PathVariable String id, @RequestBody PatchLostReportRequest req) {
        return ResponseEntity.ok(service.patchLost(id, req));
    }

    @Operation(summary = "Get ranked match suggestions < 1s (FR3, NFR-P2)")
    @GetMapping(value = "/lost-reports/{id}/matches", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<MatchResultsPayload> getMatches(
            @PathVariable String id,
            @RequestParam(defaultValue = "0.30") double minScore
    ) {
        return ResponseEntity.ok(service.matchLostReport(id, minScore));
    }

    @Operation(summary = "List paginated found items with NFR-P1 photo masking (FR2, NFR-04)")
    @GetMapping(value = "/found-items", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<Page<FoundItemResponse>> listFound(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(required = false) Integer size,
            @RequestHeader(value = "X-Campus-Role", defaultValue = "STUDENT") String role
    ) {
        return ResponseEntity.ok(service.listFound(page, size, isSecurity(role)));
    }

    @Operation(summary = "Get found item by ID with NFR-P1 masking")
    @GetMapping(value = "/found-items/{id}", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<FoundItemResponse> getFound(
            @PathVariable String id,
            @RequestHeader(value = "X-Campus-Role", defaultValue = "STUDENT") String role
    ) {
        return ResponseEntity.ok(service.getFound(id, isSecurity(role)));
    }

    @Operation(summary = "Log found item with custody locker and 60-day expiry (FR2, FR7)")
    @PostMapping(value = "/found-items", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<FoundItemResponse> createFound(
            @Valid @RequestBody CreateFoundItemRequest request,
            @RequestHeader(value = "X-Campus-Role", defaultValue = "SECURITY_DESK") String role
    ) {
        FoundItemResponse created = service.createFound(request, isSecurity(role));
        URI loc = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(loc).body(created);
    }

    @Operation(summary = "Flag 60-day unclaimed items for donation (FR7)")
    @PostMapping("/expiry-batches")
    public ResponseEntity<List<FoundItemResponse>> triggerExpiry(@RequestParam(required = false) LocalDate asOfDate) {
        return ResponseEntity.ok(service.flagExpiredItems(asOfDate == null ? LocalDate.now() : asOfDate));
    }

    private boolean isSecurity(String role) {
        return "SECURITY_DESK".equalsIgnoreCase(role) || "ADMIN".equalsIgnoreCase(role);
    }
}
