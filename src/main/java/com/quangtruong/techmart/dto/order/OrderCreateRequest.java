package com.quangtruong.techmart.dto.order;

import com.quangtruong.techmart.entity.PaymentMethod;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OrderCreateRequest {

    @NotBlank(message = "Shipping address is required")
    String shippingAddress;

    @NotBlank(message = "Phone number is required")
    String phone;

    @NotNull(message = "Payment method is required")
	PaymentMethod paymentMethod;
}
