package com.quangtruong.techmart.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.quangtruong.techmart.dto.PageResponse;
import com.quangtruong.techmart.dto.product.ProductCreateRequest;
import com.quangtruong.techmart.dto.product.ProductResponse;
import com.quangtruong.techmart.service.IProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
@Import(com.quangtruong.techmart.config.SecurityConfig.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private IProductService productService;

    @Test
    void createProduct_Admin_Success() throws Exception {
        ProductCreateRequest request = ProductCreateRequest.builder()
                .name("Keyboard")
                .price(BigDecimal.valueOf(50.0))
                .stockQuantity(10)
                .build();
        ProductResponse response = ProductResponse.builder()
                .id(1L)
                .name("Keyboard")
                .price(BigDecimal.valueOf(50.0))
                .stockQuantity(10)
                .build();

        when(productService.createProduct(any(ProductCreateRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .with(jwt().jwt(j -> j.subject("1"))
                                .authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.name").value("Keyboard"));
    }

    @Test
    void getProducts_Customer_Success() throws Exception {
        ProductResponse response = ProductResponse.builder().id(1L).name("Keyboard").build();
        PageResponse<ProductResponse> pageResponse = new PageResponse<>();
        pageResponse.setContent(Collections.singletonList(response));

        when(productService.getProducts(any(), any(), any(), any(), any(), any(), anyString(), anyString(), anyInt(), anyInt()))
                .thenReturn(pageResponse);

        mockMvc.perform(get("/api/products")
                        .with(jwt().jwt(j -> j.subject("1"))
                                .authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_CUSTOMER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].name").value("Keyboard"));
    }
}
