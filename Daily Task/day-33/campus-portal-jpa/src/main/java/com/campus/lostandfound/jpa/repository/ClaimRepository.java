package com.campus.lostandfound.jpa.repository;

import com.campus.lostandfound.jpa.entity.ClaimEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface ClaimRepository extends JpaRepository<ClaimEntity, String> {
    boolean existsByFoundItem_FoundIdAndStatusIn(String foundId, Collection<String> statuses);
    List<ClaimEntity> findByFoundItem_FoundIdAndStatus(String foundId, String status);
}
