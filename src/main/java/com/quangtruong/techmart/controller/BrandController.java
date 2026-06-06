package com.quangtruong.techmart.controller;

import com.quangtruong.techmart.dto.ApiResponse;
import com.quangtruong.techmart.dto.PageResponse;
import com.quangtruong.techmart.dto.brand.BrandRequest;
import com.quangtruong.techmart.dto.brand.BrandResponse;
import com.quangtruong.techmart.service.IBrandService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/brands")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BrandController {

    IBrandService brandService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<BrandResponse>> createBrand(
            @Valid @RequestBody BrandRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.<BrandResponse>builder()
                        .data(brandService.createBrand(request))
                        .build()
        );
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<BrandResponse>> updateBrand(
            @PathVariable Long id,
            @Valid @RequestBody BrandRequest request) {
        return ResponseEntity.ok(
                ApiResponse.<BrandResponse>builder()
                        .data(brandService.updateBrand(id, request))
                        .build()
        );
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> deleteBrand(@PathVariable Long id) {
        brandService.deleteBrand(id);
        return ResponseEntity.ok(
                ApiResponse.<String>builder()
                        .data("Brand has been deleted successfully")
                        .build()
        );
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<ApiResponse<BrandResponse>> getBrand(@PathVariable Long id) {
        return ResponseEntity.ok(
                ApiResponse.<BrandResponse>builder()
                        .data(brandService.getBrand(id))
                        .build()
        );
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<BrandResponse>>> getBrands(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        return ResponseEntity.ok(
                ApiResponse.<PageResponse<BrandResponse>>builder()
                        .data(brandService.getBrands(keyword, page, size))
                        .build()
        );
    }
}
