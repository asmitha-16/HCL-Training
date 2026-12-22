package com.campus.lostandfound.item.repository;

import com.campus.lostandfound.item.entity.FoundItemJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface FoundItemRepository extends JpaRepository<FoundItemJpaEntity, String> {

    List<FoundItemJpaEntity> findByCategoryIdAndStatusIgnoreCase(Integer categoryId, String status);

    @Query("SELECT f FROM FoundItemJpaEntity f WHERE f.status IN ('IN_CUSTODY', 'CLAIM_PENDING') AND f.expiryDate <= :asOfDate")
    List<FoundItemJpaEntity> findExpiringUnclaimedItems(@Param("asOfDate") LocalDate asOfDate);
}
