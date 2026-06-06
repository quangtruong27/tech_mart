package com.quangtruong.techmart.dto.cart;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CartItemResponse {
    Long id;
    Long productId;
    String productName;
    String productThumbnailUrl;
    BigDecimal priceAtTime;
    Integer quantity;
    BigDecimal subtotal;
}
