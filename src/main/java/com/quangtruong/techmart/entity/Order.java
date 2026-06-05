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
@Table(name = "order")
public class Order {

	@Id // Khai báo khóa chính (Primary Key)
	@GeneratedValue(strategy = GenerationType.IDENTITY) // Khóa chính tự động tăng (Auto Increment)
	Long id;

	// Thiết lập quan hệ Nhiều-Một (Many-to-One) với bảng "users".
	// FetchType.LAZY giúp tối ưu hóa hiệu năng bằng cách chỉ nạp thông tin user khi thực sự cần gọi đến.
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id", nullable = false) // Tên cột khóa ngoại trong DB
	User user;

	// Tổng giá trị đơn hàng, định nghĩa chính xác độ chia thập phân trong DB (precision và scale)
	@Column(name = "total_amount", nullable = false, precision = 15, scale = 2)
	BigDecimal totalAmount;

	// Lưu trữ trạng thái đơn hàng dạng chuỗi String trong DB (thay vì lưu dạng index số nguyên mặc định)
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	@Builder.Default
	OrderStatus status = OrderStatus.PENDING;

	@Column(name = "shipping_address", nullable = false)
	String shippingAddress;

	@Column(nullable = false, length = 20)
	String phone;

	// Thiết lập quan hệ Một-Nhiều (One-to-Many) với bảng "order_items".
	// cascade = CascadeType.ALL: Mọi thao tác lưu/xóa trên Order sẽ tự động tác động đến OrderItem đi kèm.
	// orphanRemoval = true: Tự động xóa các OrderItem mồ côi ra khỏi DB nếu chúng bị loại ra khỏi list.
	@OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
	@Builder.Default
	List<OrderItem> items = new ArrayList<>();

	// Thiết lập quan hệ Một-Một (One-to-One) hai chiều với bảng "payments".
	@OneToOne(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
	Payment payment;

	// Tự động ghi nhận thời gian tạo bản ghi
	@CreationTimestamp
	@Column(name = "created_at", updatable = false)
	LocalDateTime createdAt;

	// Tự động ghi nhận thời gian cập nhật bản ghi gần nhất
	@UpdateTimestamp
	@Column(name = "updated_at")
	LocalDateTime updatedAt;
}

