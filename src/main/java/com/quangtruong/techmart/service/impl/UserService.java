package com.quangtruong.techmart.service.impl;

import com.quangtruong.techmart.dto.PageResponse;
import com.quangtruong.techmart.dto.user.UserRequest;
import com.quangtruong.techmart.dto.user.UserResponse;
import com.quangtruong.techmart.dto.user.UserUpdateRequest;
import com.quangtruong.techmart.entity.Role;
import com.quangtruong.techmart.entity.User;
import com.quangtruong.techmart.entity.UserStatus;
import com.quangtruong.techmart.exception.AppException;
import com.quangtruong.techmart.exception.ErrorCode;
import com.quangtruong.techmart.mapper.IUserMapper;
import com.quangtruong.techmart.repository.IRoleRepository;
import com.quangtruong.techmart.repository.UserRepository;
import com.quangtruong.techmart.service.IUserService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserService implements IUserService {

    UserRepository userRepository;
    IRoleRepository roleRepository;
    IUserMapper userMapper;
    PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public UserResponse createUser(UserRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new AppException(ErrorCode.EMAIL_EXISTED);
        }

        User user = userMapper.toUser(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setStatus(UserStatus.ACTIVE);

        // Assign default CUSTOMER role. Create it dynamically if it doesn't exist.
        Role customerRole = roleRepository.findByName("CUSTOMER")
                .orElseGet(() -> roleRepository.save(
                        Role.builder()
                                .name("CUSTOMER")
                                .description("Default customer role")
                                .build()
                ));
        user.setRoles(Set.of(customerRole));

        return userMapper.toUserResponse(userRepository.save(user));
    }

    @Override
    public PageResponse<UserResponse> getUsers(int page, int size) {
        int pageIndex = page > 0 ? page - 1 : 0;
        Pageable pageable = PageRequest.of(pageIndex, size, Sort.by("id").descending());
        Page<User> userPage = userRepository.findAll(pageable);
        return new PageResponse<>(userPage.map(userMapper::toUserResponse));
    }

    @Override
    public UserResponse getUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        return userMapper.toUserResponse(user);
    }

    @Override
    @Transactional
    public UserResponse updateStatus(Long id, UserStatus status) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        // Prevent admin from blocking their own account
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getName().equals(id.toString())) {
            throw new AppException(ErrorCode.ACCESS_DENIED);
        }

        user.setStatus(status);
        return userMapper.toUserResponse(userRepository.save(user));
    }

    @Override
    public UserResponse getMyProfile() {
        User user = getCurrentUser();
        return userMapper.toUserResponse(user);
    }

    @Override
    @Transactional
    public UserResponse updateMyProfile(UserUpdateRequest request) {
        User user = getCurrentUser();

        userMapper.updateUserFromRequest(request, user);

        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        return userMapper.toUserResponse(userRepository.save(user));
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        String userIdStr = authentication.getName();
        try {
            Long userId = Long.valueOf(userIdStr);
            return userRepository.findById(userId)
                    .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        } catch (NumberFormatException e) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
    }
}
