package com.campus.lostandfound.api.controller;

import com.campus.lostandfound.api.dto.ItemDtos.*;
import com.campus.lostandfound.api.service.InMemoryItemApiService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class CategoryLocationController {

    private final InMemoryItemApiService itemService;

    public CategoryLocationController(InMemoryItemApiService itemService) {
        this.itemService = itemService;
    }

    @GetMapping(value = "/categories", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<List<CategoryResponse>> listCategories() {
        return ResponseEntity.ok(itemService.listCategories());
    }

    @GetMapping(value = "/categories/{code}/found-items", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<List<FoundItemResponse>> listFoundItemsByCategory(
            @PathVariable String code,
            @RequestHeader(value = "X-Campus-Role", defaultValue = "STUDENT") String role
    ) {
        boolean isSecurity = "SECURITY_DESK".equalsIgnoreCase(role) || "ADMIN".equalsIgnoreCase(role);
        return ResponseEntity.ok(itemService.listFoundByCategory(code, isSecurity));
    }

    @GetMapping(value = "/locations", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<List<LocationResponse>> listLocations(@RequestParam(required = false) String building) {
        return ResponseEntity.ok(itemService.listLocations(building));
    }

    @GetMapping(value = "/locations/{code}/lost-reports", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<List<LostReportResponse>> listLostReportsByLocation(@PathVariable String code) {
        return ResponseEntity.ok(itemService.listLostByLocation(code));
    }
}
