package com.quangtruong.techmart.service;

import com.quangtruong.techmart.dto.payment.PaymentRequest;
import com.quangtruong.techmart.dto.payment.PaymentResponse;

public interface IPaymentService {
    PaymentResponse getPaymentByOrderId(Long orderId);
    PaymentResponse updatePaymentStatus(Long orderId, PaymentRequest request);
}
