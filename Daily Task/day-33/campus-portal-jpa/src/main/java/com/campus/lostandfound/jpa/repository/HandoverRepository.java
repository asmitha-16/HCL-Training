package com.campus.lostandfound.jpa.repository;

import com.campus.lostandfound.jpa.entity.HandoverEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HandoverRepository extends JpaRepository<HandoverEntity, String> {
}
