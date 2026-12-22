package com.campus.lostandfound.api.controller;

import com.campus.lostandfound.api.dto.ItemDtos.*;
import com.campus.lostandfound.api.service.InMemoryItemApiService;
import org.springframework.http.MediaType;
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

    @GetMapping(produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<List<LostReportResponse>> listLostReports(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String keyword
    ) {
        return ResponseEntity.ok()
                .header("X-API-Version", "1")
                .body(itemService.searchLost(category, status, location, keyword));
    }

    @GetMapping(value = "/{id}", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<LostReportResponse> getLostReport(@PathVariable String id) {
        return ResponseEntity.ok()
                .header("X-API-Version", "1")
                .body(itemService.getLostById(id));
    }

    @PostMapping(
            consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE},
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE}
    )
    public ResponseEntity<LostReportResponse> createLostReport(@RequestBody CreateLostReportRequest request) {
        LostReportResponse created = itemService.createLost(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).header("X-API-Version", "1").body(created);
    }

    @PutMapping(
            value = "/{id}",
            consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE},
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE}
    )
    public ResponseEntity<LostReportResponse> replaceLostReport(
            @PathVariable String id,
            @RequestBody UpdateLostReportRequest request
    ) {
        return ResponseEntity.ok().header("X-API-Version", "1").body(itemService.replaceLost(id, request));
    }

    @PatchMapping(
            value = "/{id}",
            consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE},
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE}
    )
    public ResponseEntity<LostReportResponse> patchLostReport(
            @PathVariable String id,
            @RequestBody PatchLostReportRequest request
    ) {
        return ResponseEntity.ok().header("X-API-Version", "1").body(itemService.patchLost(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLostReport(@PathVariable String id) {
        itemService.deleteLost(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping(value = "/{id}/matches", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<MatchResultsResponse> getMatchSuggestions(
            @PathVariable String id,
            @RequestParam(defaultValue = "0.30") double minScore
    ) {
        return ResponseEntity.ok()
                .header("X-API-Version", "1")
                .body(itemService.findMatchesForLost(id, minScore));
    }
}
