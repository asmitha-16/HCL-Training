package com.campus.lostandfound.api.controller;

import com.campus.lostandfound.api.dto.ItemDtos.*;
import com.campus.lostandfound.api.service.InMemoryItemApiService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/lost-reports")
public class LostReportController {

    private final InMemoryItemApiService itemService;

    public LostReportController(InMemoryItemApiService itemService) {
        this.itemService = itemService;
    }

    @GetMapping
    public ResponseEntity<List<LostReportResponse>> listLostReports(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String keyword
    ) {
        return ResponseEntity.ok(itemService.searchLost(category, status, location, keyword));
    }

    @GetMapping("/{id}")
    public ResponseEntity<LostReportResponse> getLostReport(@PathVariable String id) {
        return ResponseEntity.ok(itemService.getLostById(id));
    }

    @PostMapping
    public ResponseEntity<LostReportResponse> createLostReport(@RequestBody CreateLostReportRequest request) {
        LostReportResponse created = itemService.createLost(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<LostReportResponse> replaceLostReport(
            @PathVariable String id,
            @RequestBody UpdateLostReportRequest request
    ) {
        return ResponseEntity.ok(itemService.replaceLost(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<LostReportResponse> patchLostStatus(
            @PathVariable String id,
            @RequestBody PatchLostStatusRequest request
    ) {
        return ResponseEntity.ok(itemService.patchLostStatus(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLostReport(@PathVariable String id) {
        itemService.deleteLost(id);
        return ResponseEntity.noContent().build();
    }
}
