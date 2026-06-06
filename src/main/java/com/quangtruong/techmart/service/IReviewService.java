package com.quangtruong.techmart.service;

import com.quangtruong.techmart.dto.PageResponse;
import com.quangtruong.techmart.dto.review.ReviewRequest;
import com.quangtruong.techmart.dto.review.ReviewResponse;

public interface IReviewService {
    ReviewResponse createReview(ReviewRequest request);
    ReviewResponse updateReview(Long id, ReviewRequest request);
    void deleteReview(Long id);
    PageResponse<ReviewResponse> getReviewsByProduct(Long productId, int page, int size);
    Double getAverageRating(Long productId);
}
