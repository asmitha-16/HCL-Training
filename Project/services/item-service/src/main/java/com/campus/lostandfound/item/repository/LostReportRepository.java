package com.campus.lostandfound.item.repository;

import com.campus.lostandfound.item.entity.LostReportEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface LostReportRepository extends JpaRepository<LostReportEntity, String> {

    @Query(
            value = "SELECT l FROM LostReportEntity l JOIN FETCH l.category JOIN FETCH l.location",
            countQuery = "SELECT COUNT(l) FROM LostReportEntity l"
    )
    Page<LostReportEntity> findAllWithDetails(Pageable pageable);

    @Query("SELECT l FROM LostReportEntity l JOIN FETCH l.category JOIN FETCH l.location WHERE l.lostId = :id")
    Optional<LostReportEntity> findByIdWithDetails(@Param("id") String id);
}
