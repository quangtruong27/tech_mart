package com.quangtruong.techmart.repository;

import com.quangtruong.techmart.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IReviewRepository extends JpaRepository<Review, Long> {
	Page<Review> findByProductId(Long productId, Pageable pageable);
	List<Review> findByProductId(Long productId);
	Optional<Review> findByUserIdAndProductId(Long userId, Long productId);

	@Query("SELECT AVG(r.rating) FROM Review r WHERE r.product.id = :productId")
	Double getAverageRatingForProduct(@Param("productId") Long productId);
}
