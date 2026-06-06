package com.quangtruong.techmart.mapper;

import com.quangtruong.techmart.dto.category.CategoryRequest;
import com.quangtruong.techmart.dto.category.CategoryResponse;
import com.quangtruong.techmart.entity.Category;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ICategoryMapper {

	Category toCategory(CategoryRequest request);

	CategoryResponse toCategoryResponse(Category category);

	@BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
	void updateCategoryFromRequest(CategoryRequest request, @MappingTarget Category category);
}
