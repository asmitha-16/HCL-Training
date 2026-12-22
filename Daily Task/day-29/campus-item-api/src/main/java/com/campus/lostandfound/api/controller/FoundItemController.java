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
@RequestMapping("/api/v1/found-items")
public class FoundItemController {

    private final InMemoryItemApiService itemService;

    public FoundItemController(InMemoryItemApiService itemService) {
        this.itemService = itemService;
    }

    @GetMapping(produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<List<FoundItemResponse>> listFoundItems(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String keyword,
            @RequestHeader(value = "X-Campus-Role", defaultValue = "STUDENT") String role
    ) {
        return ResponseEntity.ok()
                .header("X-API-Version", "1")
                .body(itemService.searchFound(category, status, location, keyword, isSecurity(role)));
    }

    @GetMapping(value = "/{id}", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<FoundItemResponse> getFoundItem(
            @PathVariable String id,
            @RequestHeader(value = "X-Campus-Role", defaultValue = "STUDENT") String role
    ) {
        return ResponseEntity.ok()
                .header("X-API-Version", "1")
                .body(itemService.getFoundById(id, isSecurity(role)));
    }

    @PostMapping(
            consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE},
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE}
    )
    public ResponseEntity<FoundItemResponse> createFoundItem(
            @RequestBody CreateFoundItemRequest request,
            @RequestHeader(value = "X-Campus-Role", defaultValue = "SECURITY_DESK") String role
    ) {
        FoundItemResponse created = itemService.createFound(request, isSecurity(role));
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
    public ResponseEntity<FoundItemResponse> replaceFoundItem(
            @PathVariable String id,
            @RequestBody UpdateFoundItemRequest request,
            @RequestHeader(value = "X-Campus-Role", defaultValue = "SECURITY_DESK") String role
    ) {
        return ResponseEntity.ok()
                .header("X-API-Version", "1")
                .body(itemService.replaceFound(id, request, isSecurity(role)));
    }

    @PatchMapping(
            value = "/{id}",
            consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE},
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE}
    )
    public ResponseEntity<FoundItemResponse> patchFoundItem(
            @PathVariable String id,
            @RequestBody PatchFoundItemRequest request,
            @RequestHeader(value = "X-Campus-Role", defaultValue = "SECURITY_DESK") String role
    ) {
        return ResponseEntity.ok()
                .header("X-API-Version", "1")
                .body(itemService.patchFound(id, request, isSecurity(role)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFoundItem(@PathVariable String id) {
        itemService.deleteFound(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(
            value = "/{id}/claims",
            consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE},
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE}
    )
    public ResponseEntity<ClaimResponse> submitClaim(
            @PathVariable String id,
            @RequestBody SubmitClaimRequest request
    ) {
        ClaimResponse created = itemService.submitClaimForFoundItem(id, request);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/v1/claims/{claimId}")
                .buildAndExpand(created.claimId())
                .toUri();
        return ResponseEntity.created(location).header("X-API-Version", "1").body(created);
    }

    private boolean isSecurity(String role) {
        return "SECURITY_DESK".equalsIgnoreCase(role) || "ADMIN".equalsIgnoreCase(role);
    }
}
