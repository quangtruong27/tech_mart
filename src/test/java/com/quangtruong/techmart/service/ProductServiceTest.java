package com.quangtruong.techmart.service;

import com.quangtruong.techmart.dto.PageResponse;
import com.quangtruong.techmart.dto.product.ProductCreateRequest;
import com.quangtruong.techmart.dto.product.ProductResponse;
import com.quangtruong.techmart.dto.product.ProductUpdateRequest;
import com.quangtruong.techmart.entity.Brand;
import com.quangtruong.techmart.entity.Category;
import com.quangtruong.techmart.entity.Product;
import com.quangtruong.techmart.entity.ProductStatus;
import com.quangtruong.techmart.exception.AppException;
import com.quangtruong.techmart.exception.ErrorCode;
import com.quangtruong.techmart.mapper.IProductMapper;
import com.quangtruong.techmart.repository.IBrandRepository;
import com.quangtruong.techmart.repository.ICategoryRepository;
import com.quangtruong.techmart.repository.IProductRepository;
import com.quangtruong.techmart.service.impl.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
	IProductRepository productRepository;

    @Mock
	ICategoryRepository categoryRepository;

    @Mock
	IBrandRepository brandRepository;

    @Mock
	IProductMapper productMapper;

    @InjectMocks
    ProductService productService;

    private Product product;
    private Category category;
    private Brand brand;
    private ProductCreateRequest createRequest;
    private ProductUpdateRequest updateRequest;
    private ProductResponse productResponse;

    @BeforeEach
    void setUp() {
        category = Category.builder().id(1L).name("Electronics").build();
        brand = Brand.builder().id(1L).name("Sony").build();

        product = Product.builder()
                .id(1L)
                .name("Sony TV")
                .description("Smart TV")
                .price(BigDecimal.valueOf(1000.0))
                .stockQuantity(10)
                .status(ProductStatus.ACTIVE)
                .category(category)
                .brand(brand)
                .images(new ArrayList<>())
                .build();

        createRequest = ProductCreateRequest.builder()
                .name("Sony TV")
                .description("Smart TV")
                .price(BigDecimal.valueOf(1000.0))
                .stockQuantity(10)
                .categoryId(1L)
                .brandId(1L)
                .build();

        updateRequest = ProductUpdateRequest.builder()
                .name("Sony TV")
                .description("Smart TV")
                .price(BigDecimal.valueOf(1000.0))
                .stockQuantity(10)
                .categoryId(1L)
                .brandId(1L)
                .build();

        productResponse = ProductResponse.builder()
                .id(1L)
                .name("Sony TV")
                .description("Smart TV")
                .price(BigDecimal.valueOf(1000.0))
                .stockQuantity(10)
                .status(ProductStatus.ACTIVE)
                .categoryId(1L)
                .categoryName("Electronics")
                .brandId(1L)
                .brandName("Sony")
                .images(new ArrayList<>())
                .build();
    }

    @Test
    void createProduct_Success() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(brandRepository.findById(1L)).thenReturn(Optional.of(brand));
        when(productMapper.toProduct(any(ProductCreateRequest.class))).thenReturn(product);
        when(productRepository.save(any(Product.class))).thenReturn(product);
        when(productMapper.toProductResponse(any(Product.class))).thenReturn(productResponse);

        ProductResponse result = productService.createProduct(createRequest);

        assertNotNull(result);
        assertEquals(productResponse.getName(), result.getName());
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void createProduct_CategoryNotFound_ThrowsCategoryNotFound() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.empty());

        AppException exception = assertThrows(AppException.class, () -> productService.createProduct(createRequest));
        assertEquals(ErrorCode.CATEGORY_NOT_FOUND, exception.getErrorCode());
    }

    @Test
    void updateProduct_Success() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(brandRepository.findById(1L)).thenReturn(Optional.of(brand));
        when(productRepository.save(any(Product.class))).thenReturn(product);
        when(productMapper.toProductResponse(any(Product.class))).thenReturn(productResponse);

        ProductResponse result = productService.updateProduct(1L, updateRequest);

        assertNotNull(result);
        verify(productRepository, times(1)).save(product);
    }

    @Test
    void deleteProduct_Success() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        doNothing().when(productRepository).delete(product);

        assertDoesNotThrow(() -> productService.deleteProduct(1L));
        verify(productRepository, times(1)).delete(product);
    }

    @Test
    void getProduct_Success() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productMapper.toProductResponse(product)).thenReturn(productResponse);

        ProductResponse result = productService.getProduct(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void getProducts_Success() {
        Page<Product> page = new PageImpl<>(Collections.singletonList(product));
        when(productRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);
        when(productMapper.toProductResponse(any(Product.class))).thenReturn(productResponse);

        PageResponse<ProductResponse> result = productService.getProducts(
                "Sony", null, null, null, null, null, "price", "asc", 1, 10
        );

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
    }
}
