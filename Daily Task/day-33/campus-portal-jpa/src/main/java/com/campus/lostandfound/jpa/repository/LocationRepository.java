package com.campus.lostandfound.jpa.repository;

import com.campus.lostandfound.jpa.entity.LocationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LocationRepository extends JpaRepository<LocationEntity, Integer> {
}
