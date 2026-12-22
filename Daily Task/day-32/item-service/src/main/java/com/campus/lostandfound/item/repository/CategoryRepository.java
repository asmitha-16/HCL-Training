package com.campus.lostandfound.item.repository;

import com.campus.lostandfound.item.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<CategoryJpaEntity, Integer> {
    Optional<CategoryJpaEntity> findByCategoryCodeIgnoreCase(String categoryCode);
}
