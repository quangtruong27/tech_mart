package com.quangtruong.techmart.mapper;

import com.quangtruong.techmart.dto.user.UserRequest;
import com.quangtruong.techmart.dto.user.UserResponse;
import com.quangtruong.techmart.dto.user.UserUpdateRequest;
import com.quangtruong.techmart.entity.Role;
import com.quangtruong.techmart.entity.User;
import org.mapstruct.*;

import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface IUserMapper {

	@Mapping(target = "roles", expression = "java(mapRoles(user.getRoles()))")
	UserResponse toUserResponse(User user);

	@Mapping(target = "roles", ignore = true)
	@Mapping(target = "password", ignore = true)
	User toUser(UserRequest request);

	@Mapping(target = "password", ignore = true)
	@BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
	void updateUserFromRequest(UserUpdateRequest request, @MappingTarget User user);

	default Set<String> mapRoles(Set<Role> roles) {
		if (roles == null) {
			return null;
		}
		return roles.stream()
				.map(Role::getName)
				.collect(Collectors.toSet());
	}
}
