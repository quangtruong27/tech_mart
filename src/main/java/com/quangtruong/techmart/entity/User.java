package com.quangtruong.techmart.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
@Table(name = "user")
public class User {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	Long id;

	// Email đăng nhập, định nghĩa là duy nhất (unique)
	@Column(nullable = false, unique = true)
	String email;

	@Column(nullable = false)
	String password;

	@Column(name = "full_name", nullable = false, length = 100)
	String fullName;

	@Column(length = 20)
	String phone;

	String address;

	// Lưu trạng thái người dùng (ACTIVE, INACTIVE) dưới dạng chuỗi String trong DB
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	@Builder.Default
	UserStatus status = UserStatus.ACTIVE;

	// Thiết lập quan hệ Nhiều-Nhiều (Many-to-Many) với bảng "roles" thông qua bảng trung gian "user_roles".
	// FetchType.EAGER giúp tải trước thông tin Roles của User ngay khi load User, tiện lợi cho việc phân quyền JWT.
	@ManyToMany(fetch = FetchType.EAGER)
	@JoinTable(
			name = "user_roles", // Tên bảng trung gian
			joinColumns = @JoinColumn(name = "user_id"), // Khóa ngoại trỏ đến bảng users
			inverseJoinColumns = @JoinColumn(name = "role_id") // Khóa ngoại trỏ đến bảng roles
	)
	@Builder.Default
	Set<Role> roles = new HashSet<>();

	@CreationTimestamp
	@Column(name = "created_at", updatable = false)
	LocalDateTime createdAt;

	@UpdateTimestamp
	@Column(name = "updated_at")
	LocalDateTime updatedAt;
}


