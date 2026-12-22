package com.campus.lostandfound.api.dto;

import com.campus.lostandfound.api.validation.ValidCampusEmail;
import com.campus.lostandfound.api.validation.ValidCustodyLocker;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public final class ItemDtos {
    private ItemDtos() {}

    public record CreateLostReportRequest(
            @NotBlank(message = "reporterUserId is required") String reporterUserId,
            @NotBlank(message = "reporterEmail is required") @Email @ValidCampusEmail String reporterEmail,
            @NotBlank(message = "categoryCode is required") String categoryCode,
            @NotBlank(message = "locationCode is required") String locationCode,
            @NotBlank(message = "title is required") @Size(min = 3, max = 140) String title,
            @NotBlank(message = "description is required") @Size(min = 10, max = 1000) String description,
            @NotNull(message = "lostDate is required") @PastOrPresent(message = "lostDate cannot be in the future") LocalDate lostDate,
            @Size(max = 60) String brand,
            @Size(max = 40) String color,
            @NotNull(message = "estimatedValue is required") @PositiveOrZero(message = "estimatedValue must be >= 0") BigDecimal estimatedValue
    ) {}

    public record CreateFoundItemRequest(
            @NotBlank(message = "finderUserId is required") String finderUserId,
            @NotBlank(message = "categoryCode is required") String categoryCode,
            @NotBlank(message = "locationCode is required") String locationCode,
            @NotBlank(message = "title is required") @Size(min = 3, max = 140) String title,
            @NotBlank(message = "description is required") @Size(min = 10, max = 1000) String description,
            @NotNull(message = "foundDate is required") @PastOrPresent(message = "foundDate cannot be in the future") LocalDate foundDate,
            @ValidCustodyLocker String custodyLockerId,
            @NotBlank(message = "secretVerificationHint is required (FR4)") @Size(min = 5, max = 255) String secretVerificationHint
    ) {}

    public record SubmitClaimRequest(
            @NotBlank(message = "claimantUserId is required") String claimantUserId,
            @NotBlank(message = "claimantEmail is required") @Email @ValidCampusEmail String claimantEmail,
            @NotBlank(message = "verificationAnswer is required (FR4)") @Size(min = 5, max = 500) String verificationAnswer
    ) {}

    public record LostReportResponse(
            String id,
            String title,
            String categoryCode,
            String locationCode,
            LocalDate lostDate,
            BigDecimal estimatedValue,
            String status,
            Instant createdAt
    ) {}

    public record FoundItemResponse(
            String id,
            String title,
            String categoryCode,
            String locationCode,
            LocalDate foundDate,
            LocalDate expiryDate,
            String custodyLockerId,
            String status,
            Instant createdAt
    ) {}

    public record ClaimResponse(
            String claimId,
            String foundItemId,
            String claimantUserId,
            String status,
            Instant submittedAt
    ) {}
}
