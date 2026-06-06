package com.quangtruong.techmart.dto.payment;

import com.quangtruong.techmart.entity.PaymentStatus;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PaymentRequest {

    @NotNull(message = "Payment status is required")
	PaymentStatus paymentStatus;

    String transactionId;
}
