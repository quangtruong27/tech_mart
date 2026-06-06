package com.quangtruong.techmart.dto.payment;


import com.quangtruong.techmart.entity.PaymentMethod;
import com.quangtruong.techmart.entity.PaymentStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PaymentResponse {
    Long id;
    Long orderId;
    PaymentMethod paymentMethod;
    PaymentStatus paymentStatus;
    BigDecimal amount;
    String transactionId;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}
