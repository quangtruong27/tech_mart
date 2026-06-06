package com.quangtruong.techmart.dto.user;

import com.quangtruong.techmart.entity.UserStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.Set;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserResponse {
    Long id;
    String email;
    String fullName;
    String phone;
    String address;
    UserStatus status;
    Set<String> roles;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}
