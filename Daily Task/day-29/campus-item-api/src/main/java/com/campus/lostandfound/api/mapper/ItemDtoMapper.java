package com.campus.lostandfound.api.mapper;

import com.campus.lostandfound.api.dto.ItemDtos.*;
import com.campus.lostandfound.api.model.FoundItemEntity;
import com.campus.lostandfound.api.model.LostReportEntity;
import org.springframework.stereotype.Component;

@Component
public class ItemDtoMapper {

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

    public FoundItemResponse toFoundResponse(FoundItemEntity e, boolean isSecurityDesk) {
        String photo = isSecurityDesk ? e.getOriginalPhotoUrl() : e.getMaskedPhotoUrl();
        return new FoundItemResponse(
                e.getId(),
                e.getCategoryCode(),
                e.getLocationCode(),
                e.getTitle(),
                e.getDescription(),
                e.getFoundDate(),
                e.getExpiryDate(),
                e.getCustodyLockerId(),
                photo,
                !isSecurityDesk,
                e.getStatus(),
                e.getCreatedAt()
        );
    }
}
