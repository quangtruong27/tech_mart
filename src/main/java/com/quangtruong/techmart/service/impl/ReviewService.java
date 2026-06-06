package com.quangtruong.techmart.service.impl;

import com.quangtruong.techmart.dto.PageResponse;
import com.quangtruong.techmart.dto.review.ReviewRequest;
import com.quangtruong.techmart.dto.review.ReviewResponse;
import com.quangtruong.techmart.entity.*;
import com.quangtruong.techmart.exception.AppException;
import com.quangtruong.techmart.exception.ErrorCode;
import com.quangtruong.techmart.mapper.IReviewMapper;
import com.quangtruong.techmart.repository.IProductRepository;
import com.quangtruong.techmart.repository.IOrderRepository;
import com.quangtruong.techmart.repository.IReviewRepository;
import com.quangtruong.techmart.repository.UserRepository;
import com.quangtruong.techmart.service.IReviewService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ReviewService implements IReviewService {

    IReviewRepository reviewRepository;
    IProductRepository productRepository;
    IOrderRepository orderRepository;
    UserRepository userRepository;
    IReviewMapper reviewMapper;

    @Override
    @Transactional
    public ReviewResponse createReview(ReviewRequest request) {
        User user = getCurrentUser();

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));

        // Ensure the user has purchased this product via a COMPLETED order
        List<Order> orders = orderRepository.findByUserId(user.getId());
        boolean hasPurchased = orders.stream()
                .filter(o -> o.getStatus() == OrderStatus.COMPLETED)
                .flatMap(o -> o.getItems().stream())
                .anyMatch(item -> item.getProduct() != null && item.getProduct().getId().equals(request.getProductId()));

        if (!hasPurchased) {
            throw new AppException(ErrorCode.PRODUCT_NOT_PURCHASED);
        }

        // Prevent duplicate reviews for the same product
        if (reviewRepository.findByUserIdAndProductId(user.getId(), request.getProductId()).isPresent()) {
            throw new AppException(ErrorCode.REVIEW_EXISTED);
        }

        Review review = Review.builder()
                .product(product)
                .user(user)
                .rating(request.getRating())
                .comment(request.getComment())
                .build();

        return reviewMapper.toReviewResponse(reviewRepository.save(review));
    }

    @Override
    @Transactional
    public ReviewResponse updateReview(Long id, ReviewRequest request) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.REVIEW_NOT_FOUND));

        User user = getCurrentUser();
        if (!review.getUser().getId().equals(user.getId())) {
            throw new AppException(ErrorCode.ACCESS_DENIED);
        }

        review.setRating(request.getRating());
        review.setComment(request.getComment());

        return reviewMapper.toReviewResponse(reviewRepository.save(review));
    }

    @Override
    @Transactional
    public void deleteReview(Long id) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.REVIEW_NOT_FOUND));

        User user = getCurrentUser();
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin && !review.getUser().getId().equals(user.getId())) {
            throw new AppException(ErrorCode.ACCESS_DENIED);
        }

        reviewRepository.delete(review);
    }

    @Override
    public PageResponse<ReviewResponse> getReviewsByProduct(Long productId, int page, int size) {
        if (!productRepository.existsById(productId)) {
            throw new AppException(ErrorCode.PRODUCT_NOT_FOUND);
        }

        int pageIndex = page > 0 ? page - 1 : 0;
        Pageable pageable = PageRequest.of(pageIndex, size, Sort.by("id").descending());
        Page<Review> reviewPage = reviewRepository.findByProductId(productId, pageable);

        return new PageResponse<>(reviewPage.map(reviewMapper::toReviewResponse));
    }

    @Override
    public Double getAverageRating(Long productId) {
        if (!productRepository.existsById(productId)) {
            throw new AppException(ErrorCode.PRODUCT_NOT_FOUND);
        }

        Double avg = reviewRepository.getAverageRatingForProduct(productId);
        return avg != null ? avg : 0.0;
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        String userIdStr = authentication.getName();
        try {
            Long userId = Long.valueOf(userIdStr);
            return userRepository.findById(userId)
                    .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        } catch (NumberFormatException e) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
    }
}
