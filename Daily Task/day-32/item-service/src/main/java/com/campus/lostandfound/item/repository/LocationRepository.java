package com.campus.lostandfound.item.repository;

import com.campus.lostandfound.item.entity.LocationJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LocationRepository extends JpaRepository<LocationJpaEntity, Integer> {
    Optional<LocationJpaEntity> findByLocationCodeIgnoreCase(String locationCode);
}
