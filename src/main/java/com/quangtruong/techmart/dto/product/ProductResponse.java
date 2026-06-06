package com.quangtruong.techmart.dto.product;

import com.quangtruong.techmart.entity.ProductStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProductResponse {
    Long id;
    String name;
    String description;
    BigDecimal price;
    Integer stockQuantity;
    String thumbnailUrl;
    Long categoryId;
    String categoryName;
    Long brandId;
    String brandName;
    ProductStatus status;
    List<ProductImageResponse> images;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}
