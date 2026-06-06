package com.quangtruong.techmart.exception;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;

@Getter
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum ErrorCode {
	//AUTHENTICATE
	UNAUTHORIZED(40101, "User name or password is not correct!", HttpStatus.UNAUTHORIZED),
	ACCESS_DENIED(40301, "You do not have permission to access this resource!", HttpStatus.FORBIDDEN),

	//USER
	USER_NOT_FOUND(40401, "User not found!", HttpStatus.NOT_FOUND),
	EMAIL_EXISTED(40001, "Email already exists!", HttpStatus.BAD_REQUEST),
	ROLE_NOT_FOUND(40402, "Role not found!", HttpStatus.NOT_FOUND),
	ROLE_EXISTED(40008, "Role name already exists!", HttpStatus.BAD_REQUEST),
	USER_BLOCKED(40302, "User account is locked!", HttpStatus.FORBIDDEN),

	//BRAND
	BRAND_NOT_FOUND(40403, "Brand not found!", HttpStatus.NOT_FOUND),
	BRAND_EXISTED(40002, "Brand name already exists!", HttpStatus.BAD_REQUEST),

	//CATEGORY
	CATEGORY_NOT_FOUND(40404, "Category not found!", HttpStatus.NOT_FOUND),
	CATEGORY_EXISTED(40003, "Category name already exists!", HttpStatus.BAD_REQUEST),

	//PRODUCT
	PRODUCT_NOT_FOUND(40405, "Product not found!", HttpStatus.NOT_FOUND),

	//CART
	CART_ITEM_NOT_FOUND(40406, "Cart item not found!", HttpStatus.NOT_FOUND),
	INSUFFICIENT_STOCK(40004, "Insufficient product stock!", HttpStatus.BAD_REQUEST),
	PRODUCT_INACTIVE(40005, "Product is currently inactive!", HttpStatus.BAD_REQUEST),

	//ORDER
	ORDER_NOT_FOUND(40407, "Order not found!", HttpStatus.NOT_FOUND),

	//PAYMENT
	PAYMENT_NOT_FOUND(40408, "Payment not found!", HttpStatus.NOT_FOUND),

	//REVIEW
	REVIEW_NOT_FOUND(40409, "Review not found!", HttpStatus.NOT_FOUND),
	PRODUCT_NOT_PURCHASED(40006, "You can only review products you have successfully purchased!", HttpStatus.BAD_REQUEST),
	REVIEW_EXISTED(40007, "You have already reviewed this product!", HttpStatus.BAD_REQUEST),
	;
	int code;
	String message;
	HttpStatus status;
}
