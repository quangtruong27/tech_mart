package com.quangtruong.techmart.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
@Table(name = "product")
public class Product {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	Long id;

	@Column(nullable = false)
	String name;

	@Column(columnDefinition = "TEXT")
	String description;

	// Giá sản phẩm, định nghĩa độ chia thập phân hỗ trợ tối đa 15 chữ số và 2 số sau dấu phẩy
	@Column(nullable = false, precision = 15, scale = 2)
	BigDecimal price;

	@Column(name = "stock_quantity", nullable = false)
	Integer stockQuantity;

	@Column(name = "thumbnail_url", length = 500)
	String thumbnailUrl;

	// Thiết lập quan hệ Nhiều-Một (Many-to-One) với Category. Tải dữ liệu Lazy để tiết kiệm RAM/CPU.
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "category_id")
	Category category;

	// Thiết lập quan hệ Nhiều-Một (Many-to-One) với Brand.
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "brand_id")
	Brand brand;

	// Lưu trạng thái sản phẩm dưới dạng chuỗi String trong DB (ACTIVE, INACTIVE)
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	@Builder.Default
	ProductStatus status = ProductStatus.ACTIVE;

	// Thiết lập quan hệ Một-Nhiều (One-to-Many) với bảng "product_images" (Danh sách ảnh phụ).
	// cascade = CascadeType.ALL và orphanRemoval = true bảo đảm khi xóa sản phẩm thì tất cả ảnh của nó cũng tự động bay màu trong DB.
	@OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
	@Builder.Default
	List<ProductImage> images = new ArrayList<>();

	@CreationTimestamp
	@Column(name = "created_at", updatable = false)
	LocalDateTime createdAt;

	@UpdateTimestamp
	@Column(name = "updated_at")
	LocalDateTime updatedAt;
}


