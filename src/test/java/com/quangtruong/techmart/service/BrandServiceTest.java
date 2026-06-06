package com.quangtruong.techmart.service;

import com.quangtruong.techmart.dto.PageResponse;
import com.quangtruong.techmart.dto.brand.BrandRequest;
import com.quangtruong.techmart.dto.brand.BrandResponse;
import com.quangtruong.techmart.entity.Brand;
import com.quangtruong.techmart.exception.AppException;
import com.quangtruong.techmart.exception.ErrorCode;
import com.quangtruong.techmart.mapper.IBrandMapper;
import com.quangtruong.techmart.repository.IBrandRepository;
import com.quangtruong.techmart.service.impl.BrandService;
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
class BrandServiceTest {

    @Mock
	IBrandRepository brandRepository;

    @Mock
	IBrandMapper brandMapper;

    @InjectMocks
    BrandService brandService;

    private Brand brand;
    private BrandRequest brandRequest;
    private BrandResponse brandResponse;

    @BeforeEach
    void setUp() {
        brand = Brand.builder()
                .id(1L)
                .name("Samsung")
                .description("Samsung electronics")
                .country("South Korea")
                .build();

        brandRequest = BrandRequest.builder()
                .name("Samsung")
                .description("Samsung electronics")
                .country("South Korea")
                .build();

        brandResponse = BrandResponse.builder()
                .id(1L)
                .name("Samsung")
                .description("Samsung electronics")
                .country("South Korea")
                .build();
    }

    @Test
    void createBrand_Success() {
        when(brandRepository.existsByName(anyString())).thenReturn(false);
        when(brandMapper.toBrand(any(BrandRequest.class))).thenReturn(brand);
        when(brandRepository.save(any(Brand.class))).thenReturn(brand);
        when(brandMapper.toBrandResponse(any(Brand.class))).thenReturn(brandResponse);

        BrandResponse result = brandService.createBrand(brandRequest);

        assertNotNull(result);
        assertEquals(brandResponse.getName(), result.getName());
        verify(brandRepository, times(1)).save(any(Brand.class));
    }

    @Test
    void createBrand_DuplicateName_ThrowsBrandExisted() {
        when(brandRepository.existsByName(anyString())).thenReturn(true);

        AppException exception = assertThrows(AppException.class, () -> brandService.createBrand(brandRequest));
        assertEquals(ErrorCode.BRAND_EXISTED, exception.getErrorCode());
    }

    @Test
    void updateBrand_Success() {
        when(brandRepository.findById(1L)).thenReturn(Optional.of(brand));
        when(brandRepository.existsByNameAndIdNot(anyString(), eq(1L))).thenReturn(false);
        when(brandRepository.save(any(Brand.class))).thenReturn(brand);
        when(brandMapper.toBrandResponse(any(Brand.class))).thenReturn(brandResponse);

        BrandResponse result = brandService.updateBrand(1L, brandRequest);

        assertNotNull(result);
        verify(brandRepository, times(1)).save(brand);
    }

    @Test
    void updateBrand_NotFound_ThrowsBrandNotFound() {
        when(brandRepository.findById(1L)).thenReturn(Optional.empty());

        AppException exception = assertThrows(AppException.class, () -> brandService.updateBrand(1L, brandRequest));
        assertEquals(ErrorCode.BRAND_NOT_FOUND, exception.getErrorCode());
    }

    @Test
    void updateBrand_DuplicateName_ThrowsBrandExisted() {
        when(brandRepository.findById(1L)).thenReturn(Optional.of(brand));
        when(brandRepository.existsByNameAndIdNot(anyString(), eq(1L))).thenReturn(true);

        AppException exception = assertThrows(AppException.class, () -> brandService.updateBrand(1L, brandRequest));
        assertEquals(ErrorCode.BRAND_EXISTED, exception.getErrorCode());
    }

    @Test
    void deleteBrand_Success() {
        when(brandRepository.findById(1L)).thenReturn(Optional.of(brand));
        doNothing().when(brandRepository).delete(brand);

        assertDoesNotThrow(() -> brandService.deleteBrand(1L));
        verify(brandRepository, times(1)).delete(brand);
    }

    @Test
    void deleteBrand_NotFound_ThrowsBrandNotFound() {
        when(brandRepository.findById(1L)).thenReturn(Optional.empty());

        AppException exception = assertThrows(AppException.class, () -> brandService.deleteBrand(1L));
        assertEquals(ErrorCode.BRAND_NOT_FOUND, exception.getErrorCode());
    }

    @Test
    void getBrand_Success() {
        when(brandRepository.findById(1L)).thenReturn(Optional.of(brand));
        when(brandMapper.toBrandResponse(brand)).thenReturn(brandResponse);

        BrandResponse result = brandService.getBrand(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void getBrands_WithoutKeyword_Success() {
        Page<Brand> page = new PageImpl<>(Collections.singletonList(brand));
        when(brandRepository.findAll(any(Pageable.class))).thenReturn(page);
        when(brandMapper.toBrandResponse(any(Brand.class))).thenReturn(brandResponse);

        PageResponse<BrandResponse> result = brandService.getBrands(null, 1, 10);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals("Samsung", result.getContent().get(0).getName());
    }

    @Test
    void getBrands_WithKeyword_Success() {
        Page<Brand> page = new PageImpl<>(Collections.singletonList(brand));
        when(brandRepository.findByNameContainingIgnoreCase(eq("Samsung"), any(Pageable.class))).thenReturn(page);
        when(brandMapper.toBrandResponse(any(Brand.class))).thenReturn(brandResponse);

        PageResponse<BrandResponse> result = brandService.getBrands("Samsung", 1, 10);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals("Samsung", result.getContent().get(0).getName());
    }
}
