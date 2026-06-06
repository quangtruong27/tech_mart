package com.quangtruong.techmart.repository;

import com.quangtruong.techmart.entity.Category;
import com.quangtruong.techmart.entity.CategoryStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ICategoryRepository extends JpaRepository<Category, Long> {
	Optional<Category> findByName(String name);
	boolean existsByName(String name);
	boolean existsByNameAndIdNot(String name, Long id);
	Page<Category> findByNameContainingIgnoreCase(String name, Pageable pageable);
	Page<Category> findByStatus(CategoryStatus status, Pageable pageable);
	Page<Category> findByNameContainingIgnoreCaseAndStatus(String name, CategoryStatus status, Pageable pageable);
}
