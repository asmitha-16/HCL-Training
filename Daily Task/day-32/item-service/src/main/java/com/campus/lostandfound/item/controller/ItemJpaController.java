package com.campus.lostandfound.item.controller;

import com.campus.lostandfound.item.entity.*;
import com.campus.lostandfound.item.repository.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class ItemJpaController {

    public record CreateLostRequest(
            @NotBlank String reporterUserId,
            @NotBlank String categoryCode,
            @NotBlank String locationCode,
            @NotBlank String title,
            @NotBlank String description,
            @NotNull LocalDate lostDate,
            @PositiveOrZero BigDecimal estimatedValue
    ) {}

    private final LostReportRepository lostRepo;
    private final FoundItemRepository foundRepo;
    private final CategoryRepository categoryRepo;
    private final LocationRepository locationRepo;

    public ItemJpaController(LostReportRepository lostRepo, FoundItemRepository foundRepo,
                             CategoryRepository categoryRepo, LocationRepository locationRepo) {
        this.lostRepo = lostRepo;
        this.foundRepo = foundRepo;
        this.categoryRepo = categoryRepo;
        this.locationRepo = locationRepo;
    }

    @GetMapping("/lost-reports")
    public ResponseEntity<List<LostReportJpaEntity>> listLost(@RequestParam(required = false) String keyword) {
        if (keyword != null && !keyword.isBlank()) {
            return ResponseEntity.ok(lostRepo.findByTitleContainingIgnoreCase(keyword));
        }
        return ResponseEntity.ok(lostRepo.findAll());
    }

    @PostMapping("/lost-reports")
    public ResponseEntity<LostReportJpaEntity> createLost(@Valid @RequestBody CreateLostRequest req) {
        CategoryJpaEntity cat = categoryRepo.findByCategoryCodeIgnoreCase(req.categoryCode())
                .orElseThrow(() -> new NoSuchElementException("Category not found: " + req.categoryCode()));
        LocationJpaEntity loc = locationRepo.findByLocationCodeIgnoreCase(req.locationCode())
                .orElseThrow(() -> new NoSuchElementException("Location not found: " + req.locationCode()));

        String id = "LOST-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        LostReportJpaEntity saved = lostRepo.save(new LostReportJpaEntity(
                id, req.reporterUserId(), cat.getId(), loc.getId(), req.title(), req.description(),
                req.lostDate(), null, null, req.estimatedValue(), "REPORTED"
        ));
        URI uri = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(saved.getLostId()).toUri();
        return ResponseEntity.created(uri).body(saved);
    }

    @GetMapping("/found-items/expiring")
    public ResponseEntity<List<FoundItemJpaEntity>> findExpiring(@RequestParam(required = false) LocalDate asOfDate) {
        LocalDate effective = asOfDate == null ? LocalDate.now() : asOfDate;
        return ResponseEntity.ok(foundRepo.findExpiringUnclaimedItems(effective));
    }
}
