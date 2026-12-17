package com.campus.lostandfound.item.repository;

import com.campus.lostandfound.item.entity.FoundItemEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface FoundItemRepository extends JpaRepository<FoundItemEntity, String> {

    @Query(
            value = "SELECT f FROM FoundItemEntity f JOIN FETCH f.category JOIN FETCH f.location",
            countQuery = "SELECT COUNT(f) FROM FoundItemEntity f"
    )
    Page<FoundItemEntity> findAllWithDetails(Pageable pageable);

    @Query("SELECT f FROM FoundItemEntity f JOIN FETCH f.category JOIN FETCH f.location")
    List<FoundItemEntity> findAllWithDetailsList();

    @Query("SELECT f FROM FoundItemEntity f JOIN FETCH f.category JOIN FETCH f.location WHERE f.foundId = :id")
    Optional<FoundItemEntity> findByIdWithDetails(@Param("id") String id);

    @Query("SELECT f FROM FoundItemEntity f JOIN FETCH f.category JOIN FETCH f.location WHERE f.status IN ('IN_CUSTODY', 'CLAIM_PENDING') AND f.expiryDate <= :asOfDate")
    List<FoundItemEntity> findExpiringUnclaimed(@Param("asOfDate") LocalDate asOfDate);
}
