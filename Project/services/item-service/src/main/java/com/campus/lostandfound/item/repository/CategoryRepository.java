package com.campus.lostandfound.item.repository;

import com.campus.lostandfound.item.entity.CategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategoryRepository extends JpaRepository<CategoryEntity, Integer> {
    Optional<CategoryEntity> findByCategoryCodeIgnoreCase(String categoryCode);
}
