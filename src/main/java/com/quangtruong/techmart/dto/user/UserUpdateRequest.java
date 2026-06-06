package com.quangtruong.techmart.dto.user;

import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserUpdateRequest {

    String fullName;

    String phone;

    String address;

    @Size(min = 6, message = "Password must be at least 6 characters")
    String password;
}
