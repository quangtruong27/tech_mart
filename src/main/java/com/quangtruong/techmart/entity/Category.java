package com.quangtruong.techmart.entity;


import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
@Table(name = "category")
public class Category {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	Long id;

	@Column(nullable = false, unique = true, length = 100)
	String name;

	@Column(columnDefinition = "TEXT")
	String description;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	@Builder.Default
	CategoryStatus status = CategoryStatus.ACTIVE;

	@CreationTimestamp
	@Column(name = "created_at", updatable = false)
	LocalDateTime createdAt;

	@UpdateTimestamp
	@Column(name = "updated_at")
	LocalDateTime updatedAt;
}
