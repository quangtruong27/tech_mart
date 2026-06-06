package com.quangtruong.techmart.service;

import com.quangtruong.techmart.dto.PageResponse;
import com.quangtruong.techmart.dto.role.RoleRequest;
import com.quangtruong.techmart.dto.role.RoleResponse;

public interface IRoleService {
    RoleResponse createRole(RoleRequest request);
    RoleResponse updateRole(Long id, RoleRequest request);
    void deleteRole(Long id);
    RoleResponse getRole(Long id);
    PageResponse<RoleResponse> getRoles(String keyword, int page, int size);
}
