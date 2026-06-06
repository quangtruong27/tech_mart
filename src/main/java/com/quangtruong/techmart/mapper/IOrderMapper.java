package com.quangtruong.techmart.mapper;

import com.quangtruong.techmart.dto.order.OrderItemResponse;
import com.quangtruong.techmart.dto.order.OrderResponse;
import com.quangtruong.techmart.entity.Order;
import com.quangtruong.techmart.entity.OrderItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.math.BigDecimal;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface IOrderMapper {

	@Mapping(target = "userId", source = "user.id")
	@Mapping(target = "userFullName", source = "user.fullName")
	OrderResponse toOrderResponse(Order order);

	@Mapping(target = "productId", source = "product.id")
	@Mapping(target = "productName", expression = "java(item.getProduct() != null ? item.getProduct().getName() : \"Deleted Product\")")
	@Mapping(target = "subtotal", expression = "java(calculateSubtotal(item))")
	OrderItemResponse toOrderItemResponse(OrderItem item);

	default BigDecimal calculateSubtotal(OrderItem item) {
		if (item == null || item.getPriceAtTime() == null || item.getQuantity() == null) {
			return BigDecimal.ZERO;
		}
		return item.getPriceAtTime().multiply(BigDecimal.valueOf(item.getQuantity()));
	}
}
