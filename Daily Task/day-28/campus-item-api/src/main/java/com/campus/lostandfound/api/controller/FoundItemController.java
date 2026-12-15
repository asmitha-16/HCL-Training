package com.campus.lostandfound.api.controller;

import com.campus.lostandfound.api.dto.ItemDtos.*;
import com.campus.lostandfound.api.service.InMemoryItemApiService;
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

    @GetMapping
    public ResponseEntity<List<FoundItemResponse>> listFoundItems(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String keyword,
            @RequestHeader(value = "X-Campus-Role", defaultValue = "STUDENT") String role
    ) {
        return ResponseEntity.ok(itemService.searchFound(category, status, location, keyword, isSecurity(role)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FoundItemResponse> getFoundItem(
            @PathVariable String id,
            @RequestHeader(value = "X-Campus-Role", defaultValue = "STUDENT") String role
    ) {
        return ResponseEntity.ok(itemService.getFoundById(id, isSecurity(role)));
    }

    @PostMapping
    public ResponseEntity<FoundItemResponse> createFoundItem(
            @RequestBody CreateFoundItemRequest request,
            @RequestHeader(value = "X-Campus-Role", defaultValue = "SECURITY_DESK") String role
    ) {
        FoundItemResponse created = itemService.createFound(request, isSecurity(role));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<FoundItemResponse> replaceFoundItem(
            @PathVariable String id,
            @RequestBody UpdateFoundItemRequest request,
            @RequestHeader(value = "X-Campus-Role", defaultValue = "SECURITY_DESK") String role
    ) {
        return ResponseEntity.ok(itemService.replaceFound(id, request, isSecurity(role)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFoundItem(@PathVariable String id) {
        itemService.deleteFound(id);
        return ResponseEntity.noContent().build();
    }

    private boolean isSecurity(String role) {
        return "SECURITY_DESK".equalsIgnoreCase(role) || "ADMIN".equalsIgnoreCase(role);
    }
}
