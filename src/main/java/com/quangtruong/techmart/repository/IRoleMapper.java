package com.quangtruong.techmart.repository;

import com.quangtruong.techmart.dto.role.RoleRequest;
import com.quangtruong.techmart.dto.role.RoleResponse;
import com.quangtruong.techmart.entity.Role;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface IRoleMapper {

	Role toRole(RoleRequest request);

	RoleResponse toRoleResponse(Role role);

	@BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
	void updateRoleFromRequest(RoleRequest request, @MappingTarget Role role);
}
