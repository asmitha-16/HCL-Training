package com.campus.lostandfound.jpa.repository;

import com.campus.lostandfound.jpa.entity.FoundItemEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FoundItemRepository extends JpaRepository<FoundItemEntity, String> {

    @Query("SELECT f FROM FoundItemEntity f JOIN FETCH f.category JOIN FETCH f.location")
    List<FoundItemEntity> findAllWithCategoryAndLocation();

    @Query(
            value = "SELECT f FROM FoundItemEntity f JOIN FETCH f.category JOIN FETCH f.location",
            countQuery = "SELECT COUNT(f) FROM FoundItemEntity f"
    )
    Page<FoundItemEntity> findAllWithDetails(Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT f FROM FoundItemEntity f WHERE f.foundId = :foundId")
    Optional<FoundItemEntity> findByIdForUpdate(@Param("foundId") String foundId);
}
