package com.quangtruong.techmart.repository;

import com.quangtruong.techmart.entity.Brand;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IBrandRepository extends JpaRepository<Brand, Long> {
	Optional<Brand> findByName(String name);
	boolean existsByName(String name);
	boolean existsByNameAndIdNot(String name, Long id);
	Page<Brand> findByNameContainingIgnoreCase(String name, Pageable pageable);
}