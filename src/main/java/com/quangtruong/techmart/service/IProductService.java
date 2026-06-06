package com.quangtruong.techmart.service;

import com.quangtruong.techmart.dto.PageResponse;
import com.quangtruong.techmart.dto.product.ProductCreateRequest;
import com.quangtruong.techmart.dto.product.ProductResponse;
import com.quangtruong.techmart.dto.product.ProductUpdateRequest;

import java.math.BigDecimal;

public interface IProductService {
    ProductResponse createProduct(ProductCreateRequest request);
    ProductResponse updateProduct(Long id, ProductUpdateRequest request);
    void deleteProduct(Long id);
    ProductResponse getProduct(Long id);
    PageResponse<ProductResponse> getProducts(
            String keyword,
            Long categoryId,
            Long brandId,
            BigDecimal priceMin,
            BigDecimal priceMax,
            String status,
            String sortBy,
            String sortDirection,
            int page,
            int size
    );
}
