package com.quangtruong.techmart.dto.category;

import com.quangtruong.techmart.entity.CategoryStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CategoryResponse {
    Long id;
    String name;
    String description;
    CategoryStatus status;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}
