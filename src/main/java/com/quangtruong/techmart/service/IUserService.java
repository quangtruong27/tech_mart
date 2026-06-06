package com.quangtruong.techmart.service;

import com.quangtruong.techmart.dto.PageResponse;
import com.quangtruong.techmart.dto.user.UserRequest;
import com.quangtruong.techmart.dto.user.UserResponse;
import com.quangtruong.techmart.dto.user.UserUpdateRequest;
import com.quangtruong.techmart.entity.UserStatus;


public interface IUserService {
    UserResponse createUser(UserRequest request);
    PageResponse<UserResponse> getUsers(int page, int size);
    UserResponse getUser(Long id);
    UserResponse updateStatus(Long id, UserStatus status);
    UserResponse getMyProfile();
    UserResponse updateMyProfile(UserUpdateRequest request);
}
