package com.campus.lostandfound.claim.repository;

import com.campus.lostandfound.claim.model.HandoverEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HandoverRepository extends JpaRepository<HandoverEntity, String> {
}
