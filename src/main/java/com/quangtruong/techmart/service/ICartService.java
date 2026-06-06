package com.quangtruong.techmart.service;

import com.quangtruong.techmart.dto.cart.AddToCartRequest;
import com.quangtruong.techmart.dto.cart.CartResponse;
import com.quangtruong.techmart.dto.cart.UpdateCartItemRequest;

public interface ICartService {
    CartResponse getMyCart();
    CartResponse addToCart(AddToCartRequest request);
    CartResponse updateCartItem(Long itemId, UpdateCartItemRequest request);
    CartResponse removeCartItem(Long itemId);
}
