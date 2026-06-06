package com.quangtruong.techmart.service;

import com.quangtruong.techmart.dto.authenticate.AuthenticationRequest;
import com.quangtruong.techmart.dto.authenticate.AuthenticationResponse;
import com.quangtruong.techmart.dto.introspect.IntrospectRequest;
import com.quangtruong.techmart.dto.introspect.IntrospectResponse;
import com.quangtruong.techmart.entity.Role;
import com.quangtruong.techmart.entity.User;
import com.quangtruong.techmart.entity.UserStatus;
import com.quangtruong.techmart.exception.AppException;
import com.quangtruong.techmart.exception.ErrorCode;
import com.quangtruong.techmart.repository.UserRepository;
import com.quangtruong.techmart.service.impl.AuthenticationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    @Mock
    UserRepository userRepository;

    @Mock
    PasswordEncoder passwordEncoder;

    @InjectMocks
    AuthenticationServiceImpl authenticationService;

    private User user;
    private AuthenticationRequest authRequest;

    @BeforeEach
    void setUp() {
        // Set SIGNER_KEY via reflection since it's injected from properties
        ReflectionTestUtils.setField(authenticationService, "SIGNER_KEY", "0418f54ba86755f0a1ce5f2158b5a764c5e7805928f7f37346cb35a52e3ff38b");

        Role adminRole = Role.builder().id(1L).name("ADMIN").build();

        user = User.builder()
                .id(1L)
                .email("admin@coretech.com")
                .password("hashed_password")
                .fullName("System Admin")
                .status(UserStatus.ACTIVE)
                .roles(Collections.singleton(adminRole))
                .build();

        authRequest = AuthenticationRequest.builder()
                .email("admin@coretech.com")
                .password("adminpassword")
                .build();
    }

    @Test
    void login_Success() {
        when(userRepository.findByEmail("admin@coretech.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("adminpassword", "hashed_password")).thenReturn(true);

        AuthenticationResponse response = authenticationService.login(authRequest);

        assertNotNull(response);
        assertNotNull(response.getToken());
    }

    @Test
    void login_UserNotFound_ThrowsUnauthorized() {
        when(userRepository.findByEmail("admin@coretech.com")).thenReturn(Optional.empty());

        AppException exception = assertThrows(AppException.class, () -> authenticationService.login(authRequest));
        assertEquals(ErrorCode.UNAUTHORIZED, exception.getErrorCode());
    }

    @Test
    void login_UserInactive_ThrowsUserBlocked() {
        user.setStatus(UserStatus.INACTIVE);
        when(userRepository.findByEmail("admin@coretech.com")).thenReturn(Optional.of(user));

        AppException exception = assertThrows(AppException.class, () -> authenticationService.login(authRequest));
        assertEquals(ErrorCode.USER_BLOCKED, exception.getErrorCode());
    }

    @Test
    void login_PasswordIncorrect_ThrowsUnauthorized() {
        when(userRepository.findByEmail("admin@coretech.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("adminpassword", "hashed_password")).thenReturn(false);

        AppException exception = assertThrows(AppException.class, () -> authenticationService.login(authRequest));
        assertEquals(ErrorCode.UNAUTHORIZED, exception.getErrorCode());
    }

    @Test
    void introspect_ValidToken_ReturnsTrue() {
        when(userRepository.findByEmail("admin@coretech.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("adminpassword", "hashed_password")).thenReturn(true);

        AuthenticationResponse authResponse = authenticationService.login(authRequest);
        String token = authResponse.getToken();

        IntrospectRequest introspectRequest = IntrospectRequest.builder().token(token).build();
        IntrospectResponse introspectResponse = authenticationService.introspect(introspectRequest);

        assertNotNull(introspectResponse);
        assertTrue(introspectResponse.isValid());
    }

    @Test
    void introspect_InvalidToken_ReturnsFalse() {
        IntrospectRequest introspectRequest = IntrospectRequest.builder().token("invalid_token").build();
        IntrospectResponse introspectResponse = authenticationService.introspect(introspectRequest);

        assertNotNull(introspectResponse);
        assertFalse(introspectResponse.isValid());
    }
}
