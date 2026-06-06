package com.quangtruong.techmart.service.impl;

import com.quangtruong.techmart.dto.PageResponse;
import com.quangtruong.techmart.dto.product.ProductCreateRequest;
import com.quangtruong.techmart.dto.product.ProductResponse;
import com.quangtruong.techmart.dto.product.ProductUpdateRequest;
import com.quangtruong.techmart.entity.*;
import com.quangtruong.techmart.exception.AppException;
import com.quangtruong.techmart.exception.ErrorCode;
import com.quangtruong.techmart.mapper.IProductMapper;
import com.quangtruong.techmart.repository.IBrandRepository;
import com.quangtruong.techmart.repository.ICategoryRepository;
import com.quangtruong.techmart.repository.IProductRepository;
import com.quangtruong.techmart.service.IProductService;
import jakarta.persistence.criteria.Predicate;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ProductService implements IProductService {

    IProductRepository productRepository;
    ICategoryRepository categoryRepository;
    IBrandRepository brandRepository;
    IProductMapper productMapper;

    @Override
    @Transactional
    public ProductResponse createProduct(ProductCreateRequest request) {
        Category category = null;
        if (request.getCategoryId() != null) {
            category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new AppException(ErrorCode.CATEGORY_NOT_FOUND));
        }

        Brand brand = null;
        if (request.getBrandId() != null) {
            brand = brandRepository.findById(request.getBrandId())
                    .orElseThrow(() -> new AppException(ErrorCode.BRAND_NOT_FOUND));
        }

        Product product = productMapper.toProduct(request);
        product.setCategory(category);
        product.setBrand(brand);
        if (product.getStatus() == null) {
            product.setStatus(ProductStatus.ACTIVE);
        }

        if (request.getImageUrls() != null) {
            List<ProductImage> productImages = request.getImageUrls().stream()
                    .map(url -> ProductImage.builder().imageUrl(url).product(product).build())
                    .collect(Collectors.toList());
            product.setImages(productImages);
        }

        return productMapper.toProductResponse(productRepository.save(product));
    }

    @Override
    @Transactional
    public ProductResponse updateProduct(Long id, ProductUpdateRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));

        Category category = null;
        if (request.getCategoryId() != null) {
            category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new AppException(ErrorCode.CATEGORY_NOT_FOUND));
        }

        Brand brand = null;
        if (request.getBrandId() != null) {
            brand = brandRepository.findById(request.getBrandId())
                    .orElseThrow(() -> new AppException(ErrorCode.BRAND_NOT_FOUND));
        }

        productMapper.updateProductFromRequest(request, product);
        product.setCategory(category);
        product.setBrand(brand);

        if (request.getImageUrls() != null) {
            product.getImages().clear();
            List<ProductImage> newImages = request.getImageUrls().stream()
                    .map(url -> ProductImage.builder().imageUrl(url).product(product).build())
                    .collect(Collectors.toList());
            product.getImages().addAll(newImages);
        }

        return productMapper.toProductResponse(productRepository.save(product));
    }

    @Override
    @Transactional
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));
        productRepository.delete(product);
    }

    @Override
    public ProductResponse getProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));
        return productMapper.toProductResponse(product);
    }

    @Override
    public PageResponse<ProductResponse> getProducts(
            String keyword,
            Long categoryId,
            Long brandId,
            BigDecimal priceMin,
            BigDecimal priceMax,
            String status,
            String sortBy,
            String sortDirection,
            int page,
            int size) {

        int pageIndex = page > 0 ? page - 1 : 0;
        Sort.Direction direction = "asc".equalsIgnoreCase(sortDirection) ? Sort.Direction.ASC : Sort.Direction.DESC;
        String sortProperty = "price".equalsIgnoreCase(sortBy) || "createdAt".equalsIgnoreCase(sortBy) ? sortBy : "id";
        Sort sort = Sort.by(direction, sortProperty);
        Pageable pageable = PageRequest.of(pageIndex, size, sort);

        Specification<Product> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (keyword != null && !keyword.isBlank()) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("name")),
                        "%" + keyword.toLowerCase() + "%"
                ));
            }

            if (categoryId != null) {
                predicates.add(criteriaBuilder.equal(root.get("category").get("id"), categoryId));
            }

            if (brandId != null) {
                predicates.add(criteriaBuilder.equal(root.get("brand").get("id"), brandId));
            }

            if (priceMin != null) {
                predicates.add(criteriaBuilder.ge(root.get("price"), priceMin));
            }

            if (priceMax != null) {
                predicates.add(criteriaBuilder.le(root.get("price"), priceMax));
            }

            if (status != null && !status.isBlank()) {
                try {
                    ProductStatus productStatus = ProductStatus.valueOf(status.toUpperCase());
                    predicates.add(criteriaBuilder.equal(root.get("status"), productStatus));
                } catch (IllegalArgumentException e) {
                    // Ignore invalid status enum string
                }
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };

        Page<Product> productPage = productRepository.findAll(spec, pageable);
        return new PageResponse<>(productPage.map(productMapper::toProductResponse));
    }
}
