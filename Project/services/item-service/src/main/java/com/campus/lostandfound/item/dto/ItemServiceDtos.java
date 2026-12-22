package com.campus.lostandfound.item.dto;

import com.campus.lostandfound.item.validation.ValidCustodyLocker;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public final class ItemServiceDtos {
    private ItemServiceDtos() {}

    public record CreateLostReportRequest(
            @Schema(description = "Institutional ID of the reporting student/staff member", example = "USR-STU-01")
            @NotBlank String reporterUserId,
            @Schema(description = "Catalog category code", example = "ELECTRONICS")
            @NotBlank String categoryCode,
            @Schema(description = "Campus location code where the item was lost", example = "LOC-LIB-01")
            @NotBlank String locationCode,
            @Schema(description = "Concise item title", example = "MacBook Air 13")
            @NotBlank @Size(min = 3, max = 140) String title,
            @Schema(description = "Detailed description of the lost item", example = "Space gray laptop left on 2nd floor reading table")
            @NotBlank @Size(min = 10, max = 1000) String description,
            @Schema(description = "Date the item was lost (cannot be in the future)", example = "2026-12-13")
            @NotNull @PastOrPresent LocalDate lostDate,
            @Schema(description = "Estimated monetary value in USD/INR", example = "999.00")
            @NotNull @PositiveOrZero BigDecimal estimatedValue
    ) {}

    public record PatchLostReportRequest(
            @Schema(description = "Updated item title (optional)", example = "MacBook Air 13 M2")
            @Size(min = 3, max = 140) String title,
            @Schema(description = "Updated description (optional)", example = "Space gray laptop with protective sleeve left on 2nd floor")
            @Size(min = 10, max = 1000) String description,
            @Schema(description = "Updated lifecycle status (optional)", example = "MATCHED")
            @Pattern(regexp = "^(REPORTED|MATCHED|CLAIM_PENDING|HANDED_OVER|CLOSED|EXPIRED)$",
                    message = "Status must be one of REPORTED, MATCHED, CLAIM_PENDING, HANDED_OVER, CLOSED, EXPIRED")
            String status
    ) {}

    public record LostReportResponse(
            @Schema(example = "LOST-101") String id,
            @Schema(example = "USR-STU-01") String reporterUserId,
            @Schema(example = "ELECTRONICS") String categoryCode,
            @Schema(example = "LOC-LIB-01") String locationCode,
            @Schema(example = "MacBook Air 13") String title,
            @Schema(example = "Space gray laptop left on 2nd floor reading table") String description,
            @Schema(example = "2026-12-13") LocalDate lostDate,
            @Schema(example = "999.00") BigDecimal estimatedValue,
            @Schema(example = "REPORTED") String status,
            Instant createdAt
    ) {}

    public record CreateFoundItemRequest(
            @Schema(description = "Institutional ID of the finder/desk officer", example = "USR-SEC-01")
            @NotBlank String finderUserId,
            @Schema(description = "Catalog category code", example = "ELECTRONICS")
            @NotBlank String categoryCode,
            @Schema(description = "Campus location code where the item was found", example = "LOC-LIB-01")
            @NotBlank String locationCode,
            @Schema(description = "Concise item title", example = "Apple MacBook Air 13")
            @NotBlank @Size(min = 3, max = 140) String title,
            @Schema(description = "Detailed description of the found item", example = "Found on 2nd floor reading carrel #14")
            @NotBlank @Size(min = 10, max = 1000) String description,
            @Schema(description = "Date the item was logged at the custody desk", example = "2026-12-14")
            @NotNull @PastOrPresent LocalDate foundDate,
            @Schema(description = "FR2 custody locker/bin identifier", example = "LOCKER-E10")
            @ValidCustodyLocker String custodyLockerId,
            @Schema(description = "Secret ownership verification hint (never returned to public feeds)", example = "GitHub Octocat sticker on lid")
            @NotBlank @Size(min = 5, max = 255) String secretVerificationHint,
            @Schema(description = "Optional raw photo URL (masked for non-security roles per NFR-P1)", example = "https://campus.local/photos/raw/FND-201.png")
            String originalPhotoUrl
    ) {}

    public record PatchFoundItemRequest(
            @Schema(description = "Updated description (optional)", example = "Moved to secure electronics shelf after intake inspection")
            @Size(min = 10, max = 1000) String description,
            @Schema(description = "Updated FR2 custody locker/bin identifier (optional)", example = "LOCKER-E12")
            @Pattern(regexp = "^(LOCKER|BIN)-[A-Z0-9]{2,8}$",
                    message = "Invalid custody locker format (expected LOCKER-XX or BIN-XX)")
            String custodyLockerId,
            @Schema(description = "Updated lifecycle status (optional)", example = "CLAIM_PENDING")
            @Pattern(regexp = "^(IN_CUSTODY|CLAIM_PENDING|CLAIM_APPROVED|HANDED_OVER|EXPIRED_FOR_DONATION)$",
                    message = "Status must be one of IN_CUSTODY, CLAIM_PENDING, CLAIM_APPROVED, HANDED_OVER, EXPIRED_FOR_DONATION")
            String status
    ) {}

    public record FoundItemResponse(
            @Schema(example = "FND-201") String id,
            @Schema(example = "ELECTRONICS") String categoryCode,
            @Schema(example = "LOC-LIB-01") String locationCode,
            @Schema(example = "Apple MacBook Air 13") String title,
            @Schema(example = "Found on 2nd floor reading carrel #14") String description,
            @Schema(example = "2026-12-14") LocalDate foundDate,
            @Schema(example = "2027-02-12") LocalDate expiryDate,
            @Schema(example = "LOCKER-E10") String custodyLockerId,
            @Schema(example = "https://campus.local/photos/masked/FND-201.png") String photoUrl,
            @Schema(description = "True when photo is masked for non-security roles (NFR-P1)", example = "true") boolean photoMasked,
            @Schema(example = "IN_CUSTODY") String status,
            Instant createdAt
    ) {}

    public record MatchSuggestionResponse(
            @Schema(example = "LOST-101") String lostReportId,
            @Schema(example = "FND-201") String foundItemId,
            @Schema(example = "Apple MacBook Air 13") String foundTitle,
            @Schema(example = "0.80") double overallScore,
            @Schema(example = "HIGH") String confidenceLevel,
            @Schema(example = "Cat=0.35, Loc=0.25, Date=0.2, KW=0.0") String rationale
    ) {}

    public record MatchResultsPayload(
            @Schema(example = "LOST-101") String lostReportId,
            @Schema(description = "Server-side matching duration in ms (NFR-P2: < 1000 ms)", example = "12") long executionTimeMs,
            List<MatchSuggestionResponse> matches
    ) {}

    public record CategoryResponse(
            @Schema(example = "ELECTRONICS") String categoryCode,
            @Schema(example = "Electronics & Gadgets") String displayName,
            @Schema(example = "60") int defaultExpiryDays
    ) {}

    public record LocationResponse(
            @Schema(example = "LOC-LIB-01") String locationCode,
            @Schema(example = "Central Library") String buildingName,
            @Schema(example = "2nd Floor Reading Room") String floorOrZone,
            @Schema(example = "Main Security Desk") String custodyDeskRef
    ) {}
}
