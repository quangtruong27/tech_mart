package com.quangtruong.techmart.mapper;

import com.quangtruong.techmart.dto.cart.CartItemResponse;
import com.quangtruong.techmart.dto.cart.CartResponse;
import com.quangtruong.techmart.entity.Cart;
import com.quangtruong.techmart.entity.CartItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.math.BigDecimal;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ICartMapper {

	@Mapping(target = "userId", source = "user.id")
	@Mapping(target = "totalPrice", expression = "java(calculateTotalPrice(cart))")
	CartResponse toCartResponse(Cart cart);

	@Mapping(target = "productId", source = "product.id")
	@Mapping(target = "productName", source = "product.name")
	@Mapping(target = "productThumbnailUrl", source = "product.thumbnailUrl")
	@Mapping(target = "subtotal", expression = "java(calculateSubtotal(item))")
	CartItemResponse toCartItemResponse(CartItem item);

	default BigDecimal calculateSubtotal(CartItem item) {
		if (item == null || item.getPriceAtTime() == null || item.getQuantity() == null) {
			return BigDecimal.ZERO;
		}
		return item.getPriceAtTime().multiply(BigDecimal.valueOf(item.getQuantity()));
	}

	default BigDecimal calculateTotalPrice(Cart cart) {
		if (cart == null || cart.getItems() == null) {
			return BigDecimal.ZERO;
		}
		return cart.getItems().stream()
				.map(this::calculateSubtotal)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
	}
}
