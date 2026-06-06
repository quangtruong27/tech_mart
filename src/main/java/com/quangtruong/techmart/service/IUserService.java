package com.quangtruong.coretech.service;

import com.quangtruong.coretech.dto.PageResponse;
import com.quangtruong.coretech.dto.user.UserRequest;
import com.quangtruong.coretech.dto.user.UserResponse;
import com.quangtruong.coretech.dto.user.UserUpdateRequest;
import com.quangtruong.coretech.enums.UserStatus;

public interface IUserService {
    UserResponse createUser(UserRequest request);
    PageResponse<UserResponse> getUsers(int page, int size);
    UserResponse getUser(Long id);
    UserResponse updateStatus(Long id, UserStatus status);
    UserResponse getMyProfile();
    UserResponse updateMyProfile(UserUpdateRequest request);
}
