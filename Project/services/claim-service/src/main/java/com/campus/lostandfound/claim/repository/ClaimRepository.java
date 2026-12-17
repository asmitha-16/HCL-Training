package com.campus.lostandfound.claim.repository;

import com.campus.lostandfound.claim.model.ClaimEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface ClaimRepository extends JpaRepository<ClaimEntity, String> {
    Page<ClaimEntity> findByStatusIgnoreCase(String status, Pageable pageable);
    boolean existsByFoundIdAndStatusIn(String foundId, Collection<String> statuses);
    List<ClaimEntity> findByFoundIdAndStatus(String foundId, String status);
    long countByStatus(String status);
}
