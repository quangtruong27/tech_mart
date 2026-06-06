package com.quangtruong.techmart.controller;

import com.quangtruong.techmart.dto.ApiResponse;
import com.quangtruong.techmart.dto.cart.AddToCartRequest;
import com.quangtruong.techmart.dto.cart.CartResponse;
import com.quangtruong.techmart.dto.cart.UpdateCartItemRequest;
import com.quangtruong.techmart.service.ICartService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/carts")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CartController {

    ICartService cartService;

    @GetMapping
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<ApiResponse<CartResponse>> getMyCart() {
        return ResponseEntity.ok(
                ApiResponse.<CartResponse>builder()
                        .data(cartService.getMyCart())
                        .build()
        );
    }

    @PostMapping("/items")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<ApiResponse<CartResponse>> addToCart(
            @Valid @RequestBody AddToCartRequest request) {
        return ResponseEntity.ok(
                ApiResponse.<CartResponse>builder()
                        .data(cartService.addToCart(request))
                        .build()
        );
    }

    @PutMapping("/items/{itemId}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<ApiResponse<CartResponse>> updateCartItem(
            @PathVariable Long itemId,
            @Valid @RequestBody UpdateCartItemRequest request) {
        return ResponseEntity.ok(
                ApiResponse.<CartResponse>builder()
                        .data(cartService.updateCartItem(itemId, request))
                        .build()
        );
    }

    @DeleteMapping("/items/{itemId}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<ApiResponse<CartResponse>> removeCartItem(@PathVariable Long itemId) {
        return ResponseEntity.ok(
                ApiResponse.<CartResponse>builder()
                        .data(cartService.removeCartItem(itemId))
                        .build()
        );
    }
}
