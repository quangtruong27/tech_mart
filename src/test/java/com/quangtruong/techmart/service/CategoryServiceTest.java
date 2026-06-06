package com.quangtruong.techmart.service;

import com.quangtruong.techmart.dto.PageResponse;
import com.quangtruong.techmart.dto.category.CategoryRequest;
import com.quangtruong.techmart.dto.category.CategoryResponse;
import com.quangtruong.techmart.entity.Category;
import com.quangtruong.techmart.entity.CategoryStatus;
import com.quangtruong.techmart.exception.AppException;
import com.quangtruong.techmart.exception.ErrorCode;
import com.quangtruong.techmart.mapper.ICategoryMapper;
import com.quangtruong.techmart.repository.ICategoryRepository;
import com.quangtruong.techmart.service.impl.CategoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
	ICategoryRepository categoryRepository;

    @Mock
	ICategoryMapper categoryMapper;

    @InjectMocks
    CategoryService categoryService;

    private Category category;
    private CategoryRequest categoryRequest;
    private CategoryResponse categoryResponse;

    @BeforeEach
    void setUp() {
        category = Category.builder()
                .id(1L)
                .name("Laptops")
                .description("Portable computers")
                .status(CategoryStatus.ACTIVE)
                .build();

        categoryRequest = CategoryRequest.builder()
                .name("Laptops")
                .description("Portable computers")
                .build();

        categoryResponse = CategoryResponse.builder()
                .id(1L)
                .name("Laptops")
                .description("Portable computers")
                .status(CategoryStatus.ACTIVE)
                .build();
    }

    @Test
    void createCategory_Success() {
        when(categoryRepository.existsByName(anyString())).thenReturn(false);
        when(categoryMapper.toCategory(any(CategoryRequest.class))).thenReturn(category);
        when(categoryRepository.save(any(Category.class))).thenReturn(category);
        when(categoryMapper.toCategoryResponse(any(Category.class))).thenReturn(categoryResponse);

        CategoryResponse result = categoryService.createCategory(categoryRequest);

        assertNotNull(result);
        assertEquals(categoryResponse.getName(), result.getName());
        verify(categoryRepository, times(1)).save(any(Category.class));
    }

    @Test
    void createCategory_DuplicateName_ThrowsCategoryExisted() {
        when(categoryRepository.existsByName(anyString())).thenReturn(true);

        AppException exception = assertThrows(AppException.class, () -> categoryService.createCategory(categoryRequest));
        assertEquals(ErrorCode.CATEGORY_EXISTED, exception.getErrorCode());
    }

    @Test
    void updateCategory_Success() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(categoryRepository.existsByNameAndIdNot(anyString(), eq(1L))).thenReturn(false);
        when(categoryRepository.save(any(Category.class))).thenReturn(category);
        when(categoryMapper.toCategoryResponse(any(Category.class))).thenReturn(categoryResponse);

        CategoryResponse result = categoryService.updateCategory(1L, categoryRequest);

        assertNotNull(result);
        verify(categoryRepository, times(1)).save(category);
    }

    @Test
    void updateCategory_NotFound_ThrowsCategoryNotFound() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.empty());

        AppException exception = assertThrows(AppException.class, () -> categoryService.updateCategory(1L, categoryRequest));
        assertEquals(ErrorCode.CATEGORY_NOT_FOUND, exception.getErrorCode());
    }

    @Test
    void updateCategory_DuplicateName_ThrowsCategoryExisted() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(categoryRepository.existsByNameAndIdNot(anyString(), eq(1L))).thenReturn(true);

        AppException exception = assertThrows(AppException.class, () -> categoryService.updateCategory(1L, categoryRequest));
        assertEquals(ErrorCode.CATEGORY_EXISTED, exception.getErrorCode());
    }

    @Test
    void deleteCategory_SoftDelete_Success() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(categoryRepository.save(any(Category.class))).thenReturn(category);

        categoryService.deleteCategory(1L);

        assertEquals(CategoryStatus.INACTIVE, category.getStatus());
        verify(categoryRepository, times(1)).save(category);
    }

    @Test
    void deleteCategory_NotFound_ThrowsCategoryNotFound() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.empty());

        AppException exception = assertThrows(AppException.class, () -> categoryService.deleteCategory(1L));
        assertEquals(ErrorCode.CATEGORY_NOT_FOUND, exception.getErrorCode());
    }

    @Test
    void getCategory_Success() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(categoryMapper.toCategoryResponse(category)).thenReturn(categoryResponse);

        CategoryResponse result = categoryService.getCategory(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void getCategories_WithoutKeyword_Success() {
        Page<Category> page = new PageImpl<>(Collections.singletonList(category));
        when(categoryRepository.findAll(any(Pageable.class))).thenReturn(page);
        when(categoryMapper.toCategoryResponse(any(Category.class))).thenReturn(categoryResponse);

        PageResponse<CategoryResponse> result = categoryService.getCategories(null, 1, 10);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
    }

    @Test
    void getActiveCategories_WithoutKeyword_Success() {
        Page<Category> page = new PageImpl<>(Collections.singletonList(category));
        when(categoryRepository.findByStatus(eq(CategoryStatus.ACTIVE), any(Pageable.class))).thenReturn(page);
        when(categoryMapper.toCategoryResponse(any(Category.class))).thenReturn(categoryResponse);

        PageResponse<CategoryResponse> result = categoryService.getActiveCategories(null, 1, 10);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
    }
}
