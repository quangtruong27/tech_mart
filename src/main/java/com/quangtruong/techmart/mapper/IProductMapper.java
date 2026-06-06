package com.quangtruong.techmart.mapper;

import com.quangtruong.techmart.dto.product.ProductCreateRequest;
import com.quangtruong.techmart.dto.product.ProductImageResponse;
import com.quangtruong.techmart.dto.product.ProductResponse;
import com.quangtruong.techmart.dto.product.ProductUpdateRequest;
import com.quangtruong.techmart.entity.Product;
import com.quangtruong.techmart.entity.ProductImage;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface IProductMapper {

	@Mapping(target = "category", ignore = true)
	@Mapping(target = "brand", ignore = true)
	@Mapping(target = "images", ignore = true)
	Product toProduct(ProductCreateRequest request);

	@Mapping(target = "categoryId", source = "category.id")
	@Mapping(target = "categoryName", source = "category.name")
	@Mapping(target = "brandId", source = "brand.id")
	@Mapping(target = "brandName", source = "brand.name")
	ProductResponse toProductResponse(Product product);

	@Mapping(target = "category", ignore = true)
	@Mapping(target = "brand", ignore = true)
	@Mapping(target = "images", ignore = true)
	@BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
	void updateProductFromRequest(ProductUpdateRequest request, @MappingTarget Product product);

	ProductImageResponse toProductImageResponse(ProductImage image);
}