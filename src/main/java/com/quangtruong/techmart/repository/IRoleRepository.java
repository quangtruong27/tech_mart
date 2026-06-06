package com.quangtruong.techmart.repository;

import com.quangtruong.techmart.entity.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IRoleRepository extends JpaRepository<Role, Long> {
	Optional<Role> findByName(String name);
	boolean existsByName(String name);
	boolean existsByNameAndIdNot(String name, Long id);
	Page<Role> findByNameContainingIgnoreCase(String keyword, Pageable pageable);
}
