package com.campus.lostandfound.item.repository;

import com.campus.lostandfound.item.entity.LocationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LocationRepository extends JpaRepository<LocationEntity, Integer> {
    Optional<LocationEntity> findByLocationCodeIgnoreCase(String locationCode);
}
