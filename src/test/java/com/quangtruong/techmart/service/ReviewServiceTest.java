package com.quangtruong.techmart.service;

import com.quangtruong.techmart.dto.review.ReviewRequest;
import com.quangtruong.techmart.dto.review.ReviewResponse;
import com.quangtruong.techmart.entity.*;
import com.quangtruong.techmart.exception.AppException;
import com.quangtruong.techmart.exception.ErrorCode;
import com.quangtruong.techmart.mapper.IReviewMapper;
import com.quangtruong.techmart.repository.IOrderRepository;
import com.quangtruong.techmart.repository.IProductRepository;
import com.quangtruong.techmart.repository.IReviewRepository;
import com.quangtruong.techmart.repository.UserRepository;
import com.quangtruong.techmart.service.impl.ReviewService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock
	IReviewRepository reviewRepository;

    @Mock
	IProductRepository productRepository;

    @Mock
	IOrderRepository orderRepository;

    @Mock
    UserRepository userRepository;

    @Mock
	IReviewMapper reviewMapper;

    @Mock
    Authentication authentication;

    @Mock
    SecurityContext securityContext;

    @InjectMocks
    ReviewService reviewService;

    private User user;
    private Product product;
    private Review review;
    private ReviewRequest reviewRequest;
    private ReviewResponse reviewResponse;
    private Order completedOrder;

    @BeforeEach
    void setUp() {
        user = User.builder().id(1L).email("user@example.com").build();
        product = Product.builder().id(1L).name("Laptop").status(ProductStatus.ACTIVE).price(BigDecimal.valueOf(1000.0)).build();
        review = Review.builder().id(1L).product(product).user(user).rating(5).comment("Excellent").build();

        completedOrder = Order.builder()
                .id(1L)
                .user(user)
                .status(OrderStatus.COMPLETED)
                .items(new ArrayList<>())
                .build();
        OrderItem orderItem = OrderItem.builder().order(completedOrder).product(product).quantity(1).build();
        completedOrder.getItems().add(orderItem);

        reviewRequest = ReviewRequest.builder().productId(1L).rating(5).comment("Excellent").build();
        reviewResponse = ReviewResponse.builder().id(1L).productId(1L).rating(5).comment("Excellent").build();

        SecurityContextHolder.setContext(securityContext);
        lenient().when(securityContext.getAuthentication()).thenReturn(authentication);
        lenient().when(authentication.isAuthenticated()).thenReturn(true);
        lenient().when(authentication.getName()).thenReturn("1");
        lenient().when(userRepository.findById(1L)).thenReturn(Optional.of(user));
    }

    @Test
    void createReview_Success() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(orderRepository.findByUserId(1L)).thenReturn(Collections.singletonList(completedOrder));
        when(reviewRepository.findByUserIdAndProductId(1L, 1L)).thenReturn(Optional.empty());
        when(reviewRepository.save(any(Review.class))).thenReturn(review);
        when(reviewMapper.toReviewResponse(any(Review.class))).thenReturn(reviewResponse);

        ReviewResponse result = reviewService.createReview(reviewRequest);

        assertNotNull(result);
        assertEquals(5, result.getRating());
        verify(reviewRepository, times(1)).save(any(Review.class));
    }

    @Test
    void createReview_NotPurchased_ThrowsProductNotPurchased() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(orderRepository.findByUserId(1L)).thenReturn(new ArrayList<>()); // No orders

        AppException exception = assertThrows(AppException.class, () -> reviewService.createReview(reviewRequest));
        assertEquals(ErrorCode.PRODUCT_NOT_PURCHASED, exception.getErrorCode());
    }

    @Test
    void updateReview_Success() {
        when(reviewRepository.findById(1L)).thenReturn(Optional.of(review));
        when(reviewRepository.save(any(Review.class))).thenReturn(review);
        when(reviewMapper.toReviewResponse(any(Review.class))).thenReturn(reviewResponse);

        ReviewResponse result = reviewService.updateReview(1L, reviewRequest);

        assertNotNull(result);
        verify(reviewRepository, times(1)).save(review);
    }

    @Test
    void updateReview_NonOwner_ThrowsAccessDenied() {
        User user2 = User.builder().id(2L).email("user2@example.com").build();
        when(reviewRepository.findById(1L)).thenReturn(Optional.of(review));
        when(authentication.getName()).thenReturn("2"); // Different user ID
        when(userRepository.findById(2L)).thenReturn(Optional.of(user2));

        AppException exception = assertThrows(AppException.class, () -> reviewService.updateReview(1L, reviewRequest));
        assertEquals(ErrorCode.ACCESS_DENIED, exception.getErrorCode());
    }

    @Test
    void deleteReview_OwnerCustomer_Success() {
        when(reviewRepository.findById(1L)).thenReturn(Optional.of(review));
        doReturn(Collections.singletonList(new SimpleGrantedAuthority("ROLE_CUSTOMER")))
                .when(authentication).getAuthorities();

        assertDoesNotThrow(() -> reviewService.deleteReview(1L));
        verify(reviewRepository, times(1)).delete(review);
    }

    @Test
    void deleteReview_AdminUser_Success() {
        when(reviewRepository.findById(1L)).thenReturn(Optional.of(review));
        doReturn(Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .when(authentication).getAuthorities();

        assertDoesNotThrow(() -> reviewService.deleteReview(1L));
        verify(reviewRepository, times(1)).delete(review);
    }

    @Test
    void getAverageRating_Success() {
        when(productRepository.existsById(1L)).thenReturn(true);
        when(reviewRepository.getAverageRatingForProduct(1L)).thenReturn(4.5);

        Double result = reviewService.getAverageRating(1L);

        assertEquals(4.5, result);
    }
}
