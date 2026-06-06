package com.quangtruong.techmart.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.quangtruong.techmart.dto.PageResponse;
import com.quangtruong.techmart.dto.category.CategoryRequest;
import com.quangtruong.techmart.dto.category.CategoryResponse;
import com.quangtruong.techmart.service.ICategoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CategoryController.class)
@Import(com.quangtruong.techmart.config.SecurityConfig.class)
class CategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ICategoryService categoryService;

    @Test
    void createCategory_Admin_Success() throws Exception {
        CategoryRequest request = CategoryRequest.builder().name("Laptops").build();
        CategoryResponse response = CategoryResponse.builder().id(1L).name("Laptops").build();

        when(categoryService.createCategory(any(CategoryRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .with(jwt().jwt(j -> j.subject("1"))
                                .authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.name").value("Laptops"));
    }

    @Test
    void getCategories_Admin_Success() throws Exception {
        CategoryResponse response = CategoryResponse.builder().id(1L).name("Laptops").build();
        PageResponse<CategoryResponse> pageResponse = new PageResponse<>();
        pageResponse.setContent(Collections.singletonList(response));

        when(categoryService.getCategories(any(), anyInt(), anyInt())).thenReturn(pageResponse);

        mockMvc.perform(get("/api/categories")
                        .with(jwt().jwt(j -> j.subject("1"))
                                .authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].name").value("Laptops"));
    }

    @Test
    void getActiveCategories_Customer_Success() throws Exception {
        CategoryResponse response = CategoryResponse.builder().id(1L).name("Laptops").build();
        PageResponse<CategoryResponse> pageResponse = new PageResponse<>();
        pageResponse.setContent(Collections.singletonList(response));

        when(categoryService.getActiveCategories(any(), anyInt(), anyInt())).thenReturn(pageResponse);

        mockMvc.perform(get("/api/categories/active")
                        .with(jwt().jwt(j -> j.subject("1"))
                                .authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_CUSTOMER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].name").value("Laptops"));
    }

    @Test
    void deleteCategory_Admin_Success() throws Exception {
        doNothing().when(categoryService).deleteCategory(1L);

        mockMvc.perform(delete("/api/categories/1")
                        .with(jwt().jwt(j -> j.subject("1"))
                                .authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("Category has been soft-deleted successfully"));
    }
}
