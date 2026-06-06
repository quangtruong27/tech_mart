package com.quangtruong.techmart.service;

import com.quangtruong.techmart.dto.PageResponse;
import com.quangtruong.techmart.dto.role.RoleRequest;
import com.quangtruong.techmart.dto.role.RoleResponse;
import com.quangtruong.techmart.entity.Role;
import com.quangtruong.techmart.exception.AppException;
import com.quangtruong.techmart.exception.ErrorCode;
import com.quangtruong.techmart.repository.IRoleMapper;
import com.quangtruong.techmart.repository.IRoleRepository;
import com.quangtruong.techmart.service.impl.RoleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RoleServiceTest {

    @Mock
	IRoleRepository roleRepository;

    @Mock
	IRoleMapper roleMapper;

    @InjectMocks
    RoleService roleService;

    private Role role;
    private RoleRequest roleRequest;
    private RoleResponse roleResponse;

    @BeforeEach
    void setUp() {
        role = Role.builder()
                .id(3L)
                .name("MANAGER")
                .description("Store Manager")
                .build();

        roleRequest = RoleRequest.builder()
                .name("MANAGER")
                .description("Store Manager")
                .build();

        roleResponse = RoleResponse.builder()
                .id(3L)
                .name("MANAGER")
                .description("Store Manager")
                .build();
    }

    @Test
    void createRole_Success() {
        when(roleRepository.existsByName(anyString())).thenReturn(false);
        when(roleMapper.toRole(any(RoleRequest.class))).thenReturn(role);
        when(roleRepository.save(any(Role.class))).thenReturn(role);
        when(roleMapper.toRoleResponse(any(Role.class))).thenReturn(roleResponse);

        RoleResponse result = roleService.createRole(roleRequest);

        assertNotNull(result);
        assertEquals(roleResponse.getName(), result.getName());
        verify(roleRepository, times(1)).save(any(Role.class));
    }

    @Test
    void createRole_DuplicateName_ThrowsRoleExisted() {
        when(roleRepository.existsByName(anyString())).thenReturn(true);

        AppException exception = assertThrows(AppException.class, () -> roleService.createRole(roleRequest));
        assertEquals(ErrorCode.ROLE_EXISTED, exception.getErrorCode());
    }

    @Test
    void updateRole_Success() {
        when(roleRepository.findById(3L)).thenReturn(Optional.of(role));
        when(roleRepository.existsByNameAndIdNot(anyString(), eq(3L))).thenReturn(false);
        when(roleRepository.save(any(Role.class))).thenReturn(role);
        when(roleMapper.toRoleResponse(any(Role.class))).thenReturn(roleResponse);

        RoleResponse result = roleService.updateRole(3L, roleRequest);

        assertNotNull(result);
        verify(roleRepository, times(1)).save(role);
    }

    @Test
    void updateRole_NotFound_ThrowsRoleNotFound() {
        when(roleRepository.findById(3L)).thenReturn(Optional.empty());

        AppException exception = assertThrows(AppException.class, () -> roleService.updateRole(3L, roleRequest));
        assertEquals(ErrorCode.ROLE_NOT_FOUND, exception.getErrorCode());
    }

    @Test
    void updateRole_DuplicateName_ThrowsRoleExisted() {
        when(roleRepository.findById(3L)).thenReturn(Optional.of(role));
        when(roleRepository.existsByNameAndIdNot(anyString(), eq(3L))).thenReturn(true);

        AppException exception = assertThrows(AppException.class, () -> roleService.updateRole(3L, roleRequest));
        assertEquals(ErrorCode.ROLE_EXISTED, exception.getErrorCode());
    }

    @Test
    void deleteRole_Success() {
        when(roleRepository.findById(3L)).thenReturn(Optional.of(role));
        doNothing().when(roleRepository).delete(role);

        assertDoesNotThrow(() -> roleService.deleteRole(3L));
        verify(roleRepository, times(1)).delete(role);
    }

    @Test
    void deleteRole_DefaultAdmin_ThrowsAccessDenied() {
        Role adminRole = Role.builder().id(1L).name("ADMIN").build();
        when(roleRepository.findById(1L)).thenReturn(Optional.of(adminRole));

        AppException exception = assertThrows(AppException.class, () -> roleService.deleteRole(1L));
        assertEquals(ErrorCode.ACCESS_DENIED, exception.getErrorCode());
    }

    @Test
    void deleteRole_NotFound_ThrowsRoleNotFound() {
        when(roleRepository.findById(3L)).thenReturn(Optional.empty());

        AppException exception = assertThrows(AppException.class, () -> roleService.deleteRole(3L));
        assertEquals(ErrorCode.ROLE_NOT_FOUND, exception.getErrorCode());
    }

    @Test
    void getRole_Success() {
        when(roleRepository.findById(3L)).thenReturn(Optional.of(role));
        when(roleMapper.toRoleResponse(role)).thenReturn(roleResponse);

        RoleResponse result = roleService.getRole(3L);

        assertNotNull(result);
        assertEquals(3L, result.getId());
    }

    @Test
    void getRoles_WithoutKeyword_Success() {
        Page<Role> page = new PageImpl<>(Collections.singletonList(role));
        when(roleRepository.findAll(any(Pageable.class))).thenReturn(page);
        when(roleMapper.toRoleResponse(any(Role.class))).thenReturn(roleResponse);

        PageResponse<RoleResponse> result = roleService.getRoles(null, 1, 10);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals("MANAGER", result.getContent().get(0).getName());
    }

    @Test
    void getRoles_WithKeyword_Success() {
        Page<Role> page = new PageImpl<>(Collections.singletonList(role));
        when(roleRepository.findByNameContainingIgnoreCase(eq("MANAGER"), any(Pageable.class))).thenReturn(page);
        when(roleMapper.toRoleResponse(any(Role.class))).thenReturn(roleResponse);

        PageResponse<RoleResponse> result = roleService.getRoles("MANAGER", 1, 10);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals("MANAGER", result.getContent().get(0).getName());
    }
}
