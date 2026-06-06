package com.quangtruong.techmart.service;

import com.quangtruong.techmart.dto.PageResponse;
import com.quangtruong.techmart.dto.category.CategoryRequest;
import com.quangtruong.techmart.dto.category.CategoryResponse;

public interface ICategoryService {
	CategoryResponse createCategory(CategoryRequest request);
	CategoryResponse updateCategory(Long id, CategoryRequest request);
	void deleteCategory(Long id); // Soft delete
	CategoryResponse getCategory(Long id);
	PageResponse<CategoryResponse> getCategories(String keyword, int page, int size); // For Admin
	PageResponse<CategoryResponse> getActiveCategories(String keyword, int page, int size); // For Customer
}

