package com.quangtruong.techmart.service.impl;

import com.quangtruong.techmart.dto.PageResponse;
import com.quangtruong.techmart.dto.category.CategoryRequest;
import com.quangtruong.techmart.dto.category.CategoryResponse;
import com.quangtruong.techmart.entity.Category;
import com.quangtruong.techmart.entity.CategoryStatus;
import com.quangtruong.techmart.exception.AppException;
import com.quangtruong.techmart.exception.ErrorCode;
import com.quangtruong.techmart.mapper.ICategoryMapper;
import com.quangtruong.techmart.repository.ICategoryRepository;
import com.quangtruong.techmart.service.ICategoryService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CategoryService implements ICategoryService {

    ICategoryRepository categoryRepository;
    ICategoryMapper categoryMapper;

    @Override
    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {
        if (categoryRepository.existsByName(request.getName())) {
            throw new AppException(ErrorCode.CATEGORY_EXISTED);
        }

        Category category = categoryMapper.toCategory(request);
        if (category.getStatus() == null) {
            category.setStatus(CategoryStatus.ACTIVE);
        }

        return categoryMapper.toCategoryResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional
    public CategoryResponse updateCategory(Long id, CategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.CATEGORY_NOT_FOUND));

        if (categoryRepository.existsByNameAndIdNot(request.getName(), id)) {
            throw new AppException(ErrorCode.CATEGORY_EXISTED);
        }

        categoryMapper.updateCategoryFromRequest(request, category);
        return categoryMapper.toCategoryResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional
    public void deleteCategory(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.CATEGORY_NOT_FOUND));
        
        // Soft delete: update status to INACTIVE
        category.setStatus(CategoryStatus.INACTIVE);
        categoryRepository.save(category);
    }

    @Override
    public CategoryResponse getCategory(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.CATEGORY_NOT_FOUND));
        return categoryMapper.toCategoryResponse(category);
    }

    @Override
    public PageResponse<CategoryResponse> getCategories(String keyword, int page, int size) {
        int pageIndex = page > 0 ? page - 1 : 0;
        Pageable pageable = PageRequest.of(pageIndex, size, Sort.by("id").descending());

        Page<Category> categoryPage;
        if (keyword != null && !keyword.isBlank()) {
            categoryPage = categoryRepository.findByNameContainingIgnoreCase(keyword, pageable);
        } else {
            categoryPage = categoryRepository.findAll(pageable);
        }

        return new PageResponse<>(categoryPage.map(categoryMapper::toCategoryResponse));
    }

    @Override
    public PageResponse<CategoryResponse> getActiveCategories(String keyword, int page, int size) {
        int pageIndex = page > 0 ? page - 1 : 0;
        Pageable pageable = PageRequest.of(pageIndex, size, Sort.by("id").descending());

        Page<Category> categoryPage;
        if (keyword != null && !keyword.isBlank()) {
            categoryPage = categoryRepository.findByNameContainingIgnoreCaseAndStatus(keyword, CategoryStatus.ACTIVE, pageable);
        } else {
            categoryPage = categoryRepository.findByStatus(CategoryStatus.ACTIVE, pageable);
        }

        return new PageResponse<>(categoryPage.map(categoryMapper::toCategoryResponse));
    }
}
