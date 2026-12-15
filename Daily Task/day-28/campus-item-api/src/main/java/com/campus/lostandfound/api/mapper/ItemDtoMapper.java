package com.campus.lostandfound.api.mapper;

import com.campus.lostandfound.api.dto.ItemDtos.*;
import com.campus.lostandfound.api.model.FoundItemEntity;
import com.campus.lostandfound.api.model.LostReportEntity;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Component
public class ItemDtoMapper {

    public LostReportEntity toLostEntity(String id, CreateLostReportRequest req) {
        return new LostReportEntity(
                id,
                req.reporterUserId() != null && !req.reporterUserId().isBlank() ? req.reporterUserId().trim() : "USR-001",
                req.categoryCode().trim().toUpperCase(),
                req.locationCode().trim().toUpperCase(),
                req.title().trim(),
                req.description() != null ? req.description().trim() : "",
                req.lostDate() != null ? req.lostDate() : LocalDate.now(),
                req.brand() != null ? req.brand().trim() : "",
                req.color() != null ? req.color().trim() : "",
                req.estimatedValue() != null ? req.estimatedValue() : BigDecimal.ZERO,
                "REPORTED",
                Instant.now()
        );
    }

    public LostReportResponse toLostResponse(LostReportEntity e) {
        return new LostReportResponse(
                e.getId(),
                e.getReporterUserId(),
                e.getCategoryCode(),
                e.getLocationCode(),
                e.getTitle(),
                e.getDescription(),
                e.getLostDate(),
                e.getBrand(),
                e.getColor(),
                e.getEstimatedValue(),
                e.getStatus(),
                e.getCreatedAt()
        );
    }

    public FoundItemEntity toFoundEntity(String id, CreateFoundItemRequest req) {
        LocalDate foundDate = req.foundDate() != null ? req.foundDate() : LocalDate.now();
        LocalDate expiryDate = foundDate.plusDays(60);
        String original = req.originalPhotoUrl() != null && !req.originalPhotoUrl().isBlank()
                ? req.originalPhotoUrl().trim()
                : "/photos/original/" + id + ".png";
        String masked = "/photos/masked/" + id + ".png";
        return new FoundItemEntity(
                id,
                req.finderUserId() != null && !req.finderUserId().isBlank() ? req.finderUserId().trim() : "USR-004",
                req.categoryCode().trim().toUpperCase(),
                req.locationCode().trim().toUpperCase(),
                req.title().trim(),
                req.description() != null ? req.description().trim() : "",
                foundDate,
                expiryDate,
                req.custodyLockerId().trim().toUpperCase(),
                req.secretVerificationHint() != null ? req.secretVerificationHint().trim() : "Verify at Security Desk",
                original,
                masked,
                "IN_CUSTODY",
                Instant.now()
        );
    }

    public FoundItemResponse toFoundResponse(FoundItemEntity e, boolean isSecurityPrivileged) {
        // NFR-P1: Mask sensitive photos unless viewer is SECURITY_DESK or ADMIN
        String visiblePhoto = isSecurityPrivileged ? e.getOriginalPhotoUrl() : e.getMaskedPhotoUrl();
        return new FoundItemResponse(
                e.getId(),
                e.getCategoryCode(),
                e.getLocationCode(),
                e.getTitle(),
                e.getDescription(),
                e.getFoundDate(),
                e.getExpiryDate(),
                e.getCustodyLockerId(),
                visiblePhoto,
                !isSecurityPrivileged,
                e.getStatus(),
                e.getCreatedAt()
        );
    }
}
