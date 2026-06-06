package com.quangtruong.techmart.mapper;

import com.quangtruong.techmart.dto.brand.BrandRequest;
import com.quangtruong.techmart.dto.brand.BrandResponse;
import com.quangtruong.techmart.entity.Brand;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface IBrandMapper {

	Brand toBrand(BrandRequest request);

	BrandResponse toBrandResponse(Brand brand);

	@BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
	void updateBrandFromRequest(BrandRequest request, @MappingTarget Brand brand);
}
