package com.quangtruong.techmart.dto.order;

import com.quangtruong.techmart.entity.OrderStatus;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OrderStatusUpdateRequest {

    @NotNull(message = "Order status is required")
	OrderStatus status;
}
