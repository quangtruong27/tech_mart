package com.quangtruong.techmart.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.quangtruong.techmart.dto.PageResponse;
import com.quangtruong.techmart.dto.review.ReviewRequest;
import com.quangtruong.techmart.dto.review.ReviewResponse;
import com.quangtruong.techmart.service.IReviewService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ReviewController.class)
@Import(com.quangtruong.techmart.config.SecurityConfig.class)
class ReviewControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private IReviewService reviewService;

    @Test
    void createReview_Customer_Success() throws Exception {
        ReviewRequest request = ReviewRequest.builder()
                .productId(1L)
                .rating(5)
                .comment("Excellent product!")
                .build();
        ReviewResponse response = ReviewResponse.builder()
                .id(1L)
                .productId(1L)
                .rating(5)
                .comment("Excellent product!")
                .build();

        when(reviewService.createReview(any(ReviewRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .with(jwt().jwt(j -> j.subject("2"))
                                .authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_CUSTOMER"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.comment").value("Excellent product!"))
                .andExpect(jsonPath("$.data.rating").value(5));
    }

    @Test
    void createReview_ValidationError_BadRequest() throws Exception {
        ReviewRequest request = ReviewRequest.builder()
                .productId(1L)
                .rating(6) // Invalid rating (> 5)
                .comment("Oops")
                .build();

        mockMvc.perform(post("/api/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .with(jwt().jwt(j -> j.subject("2"))
                                .authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_CUSTOMER"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateReview_Customer_Success() throws Exception {
        ReviewRequest request = ReviewRequest.builder()
                .rating(4)
                .comment("Good enough")
                .build();
        ReviewResponse response = ReviewResponse.builder()
                .id(1L)
                .rating(4)
                .comment("Good enough")
                .build();

        when(reviewService.updateReview(eq(1L), any(ReviewRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/reviews/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .with(jwt().jwt(j -> j.subject("2"))
                                .authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_CUSTOMER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.rating").value(4))
                .andExpect(jsonPath("$.data.comment").value("Good enough"));
    }

    @Test
    void deleteReview_Customer_Success() throws Exception {
        doNothing().when(reviewService).deleteReview(1L);

        mockMvc.perform(delete("/api/reviews/1")
                        .with(jwt().jwt(j -> j.subject("2"))
                                .authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_CUSTOMER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("Review has been deleted successfully"));
    }

    @Test
    void getReviewsByProduct_Success() throws Exception {
        ReviewResponse response = ReviewResponse.builder().id(1L).rating(5).comment("Nice").build();
        PageResponse<ReviewResponse> pageResponse = new PageResponse<>();
        pageResponse.setContent(Collections.singletonList(response));

        when(reviewService.getReviewsByProduct(eq(1L), anyInt(), anyInt())).thenReturn(pageResponse);

        mockMvc.perform(get("/api/reviews/products/1")
                        .param("page", "1")
                        .param("size", "10")
                        .with(jwt().jwt(j -> j.subject("2"))
                                .authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_CUSTOMER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].comment").value("Nice"));
    }

    @Test
    void getAverageRating_Success() throws Exception {
        when(reviewService.getAverageRating(1L)).thenReturn(4.5);

        mockMvc.perform(get("/api/reviews/products/1/average")
                        .with(jwt().jwt(j -> j.subject("2"))
                                .authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_CUSTOMER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(4.5));
    }
}
