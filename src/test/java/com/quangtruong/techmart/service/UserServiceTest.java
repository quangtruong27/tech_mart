package com.quangtruong.techmart.service;

import com.quangtruong.techmart.dto.user.UserRequest;
import com.quangtruong.techmart.dto.user.UserResponse;
import com.quangtruong.techmart.entity.Role;
import com.quangtruong.techmart.entity.User;
import com.quangtruong.techmart.entity.UserStatus;
import com.quangtruong.techmart.exception.AppException;
import com.quangtruong.techmart.exception.ErrorCode;
import com.quangtruong.techmart.mapper.IUserMapper;
import com.quangtruong.techmart.repository.IRoleRepository;
import com.quangtruong.techmart.repository.UserRepository;
import com.quangtruong.techmart.service.impl.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    UserRepository userRepository;

    @Mock
	IRoleRepository roleRepository;

    @Mock
	IUserMapper userMapper;

    @Mock
    PasswordEncoder passwordEncoder;

    @Mock
    Authentication authentication;

    @Mock
    SecurityContext securityContext;

    @InjectMocks
    UserService userService;

    private User user;
    private UserRequest userRequest;
    private UserResponse userResponse;

    @BeforeEach
    void setUp() {
        Role customerRole = Role.builder().id(1L).name("CUSTOMER").description("Default customer role").build();
        user = User.builder()
                .id(1L)
                .email("test@example.com")
                .password("hashed_password")
                .fullName("Test User")
                .status(UserStatus.ACTIVE)
                .roles(Set.of(customerRole))
                .build();

        userRequest = UserRequest.builder()
                .email("test@example.com")
                .password("password123")
                .fullName("Test User")
                .build();

        userResponse = UserResponse.builder()
                .id(1L)
                .email("test@example.com")
                .fullName("Test User")
                .status(UserStatus.ACTIVE)
                .roles(Set.of("CUSTOMER"))
                .build();
    }

    @Test
    void createUser_Success() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(userMapper.toUser(any(UserRequest.class))).thenReturn(user);
        when(passwordEncoder.encode(anyString())).thenReturn("hashed_password");
        when(roleRepository.findByName("CUSTOMER")).thenReturn(Optional.of(Role.builder().name("CUSTOMER").build()));
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(userMapper.toUserResponse(any(User.class))).thenReturn(userResponse);

        UserResponse result = userService.createUser(userRequest);

        assertNotNull(result);
        assertEquals(userResponse.getEmail(), result.getEmail());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void createUser_EmailExisted() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));

        AppException exception = assertThrows(AppException.class, () -> userService.createUser(userRequest));
        assertEquals(ErrorCode.EMAIL_EXISTED, exception.getErrorCode());
    }

    @Test
    void getUser_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userMapper.toUserResponse(user)).thenReturn(userResponse);

        UserResponse result = userService.getUser(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void getUser_NotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        AppException exception = assertThrows(AppException.class, () -> userService.getUser(1L));
        assertEquals(ErrorCode.USER_NOT_FOUND, exception.getErrorCode());
    }

    @Test
    void updateStatus_Success() {
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("2"); // Different user ID, no self-lock

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(userMapper.toUserResponse(any(User.class))).thenReturn(userResponse);

        UserResponse result = userService.updateStatus(1L, UserStatus.INACTIVE);

        assertNotNull(result);
        verify(userRepository, times(1)).save(user);
    }

    @Test
    void updateStatus_SelfLock_ThrowsAccessDenied() {
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("1"); // Self ID

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        AppException exception = assertThrows(AppException.class, () -> userService.updateStatus(1L, UserStatus.INACTIVE));
        assertEquals(ErrorCode.ACCESS_DENIED, exception.getErrorCode());
    }
}
