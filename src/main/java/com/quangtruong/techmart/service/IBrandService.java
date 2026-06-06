package com.quangtruong.techmart.service;

import com.quangtruong.techmart.dto.PageResponse;
import com.quangtruong.techmart.dto.brand.BrandRequest;
import com.quangtruong.techmart.dto.brand.BrandResponse;

public interface IBrandService {
    BrandResponse createBrand(BrandRequest request);
    BrandResponse updateBrand(Long id, BrandRequest request);
    void deleteBrand(Long id);
    BrandResponse getBrand(Long id);
    PageResponse<BrandResponse> getBrands(String keyword, int page, int size);
}
