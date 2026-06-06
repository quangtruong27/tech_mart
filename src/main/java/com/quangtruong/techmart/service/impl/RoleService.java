package com.quangtruong.techmart.service.impl;

import com.quangtruong.techmart.dto.PageResponse;
import com.quangtruong.techmart.dto.role.RoleRequest;
import com.quangtruong.techmart.dto.role.RoleResponse;
import com.quangtruong.techmart.entity.Role;
import com.quangtruong.techmart.exception.AppException;
import com.quangtruong.techmart.exception.ErrorCode;
import com.quangtruong.techmart.service.IRoleService;
import com.quangtruong.techmart.repository.IRoleMapper;
import com.quangtruong.techmart.repository.IRoleRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RoleService implements IRoleService {

    IRoleRepository roleRepository;
    IRoleMapper roleMapper;

    @Override
    @Transactional
    public RoleResponse createRole(RoleRequest request) {
        if (roleRepository.existsByName(request.getName())) {
            throw new AppException(ErrorCode.ROLE_EXISTED);
        }

        Role role = roleMapper.toRole(request);
        return roleMapper.toRoleResponse(roleRepository.save(role));
    }

    @Override
    @Transactional
    public RoleResponse updateRole(Long id, RoleRequest request) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.ROLE_NOT_FOUND));

        if (roleRepository.existsByNameAndIdNot(request.getName(), id)) {
            throw new AppException(ErrorCode.ROLE_EXISTED);
        }

        roleMapper.updateRoleFromRequest(request, role);
        return roleMapper.toRoleResponse(roleRepository.save(role));
    }

    @Override
    @Transactional
    public void deleteRole(Long id) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.ROLE_NOT_FOUND));
        
        // Prevent deleting default roles ADMIN or CUSTOMER if they are critical to the system.
        // But if needed, we can just allow it, or do a check. Let's block deleting default ones to protect system integrity:
        if ("ADMIN".equalsIgnoreCase(role.getName()) || "CUSTOMER".equalsIgnoreCase(role.getName())) {
            throw new AppException(ErrorCode.ACCESS_DENIED);
        }

        roleRepository.delete(role);
    }

    @Override
    public RoleResponse getRole(Long id) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.ROLE_NOT_FOUND));
        return roleMapper.toRoleResponse(role);
    }

    @Override
    public PageResponse<RoleResponse> getRoles(String keyword, int page, int size) {
        int pageIndex = page > 0 ? page - 1 : 0;
        Pageable pageable = PageRequest.of(pageIndex, size, Sort.by("id").descending());

        Page<Role> rolePage;
        if (keyword != null && !keyword.isBlank()) {
            rolePage = roleRepository.findByNameContainingIgnoreCase(keyword, pageable);
        } else {
            rolePage = roleRepository.findAll(pageable);
        }

        return new PageResponse<>(rolePage.map(roleMapper::toRoleResponse));
    }
}
