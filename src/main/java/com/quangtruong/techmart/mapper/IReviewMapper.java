package com.quangtruong.techmart.mapper;

import com.quangtruong.techmart.dto.review.ReviewResponse;
import com.quangtruong.techmart.entity.Review;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface IReviewMapper {

	@Mapping(target = "productId", source = "product.id")
	@Mapping(target = "productName", source = "product.name")
	@Mapping(target = "userId", source = "user.id")
	@Mapping(target = "userFullName", source = "user.fullName")
	ReviewResponse toReviewResponse(Review review);
}
