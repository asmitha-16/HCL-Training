package com.campus.lostandfound.item.repository;

import com.campus.lostandfound.item.entity.LostReportJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface LostReportRepository extends JpaRepository<LostReportJpaEntity, String> {

    List<LostReportJpaEntity> findByStatusIgnoreCase(String status);

    List<LostReportJpaEntity> findByTitleContainingIgnoreCase(String keyword);

    @Query("SELECT l FROM LostReportJpaEntity l WHERE l.categoryId = :categoryId AND l.status IN ('REPORTED', 'MATCHED')")
    List<LostReportJpaEntity> findActiveLostByCategory(@Param("categoryId") Integer categoryId);
}
