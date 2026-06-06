package com.quangtruong.techmart.controller;

import com.quangtruong.techmart.dto.ApiResponse;
import com.quangtruong.techmart.dto.payment.PaymentRequest;
import com.quangtruong.techmart.dto.payment.PaymentResponse;
import com.quangtruong.techmart.service.IPaymentService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PaymentController {

    IPaymentService paymentService;

    @GetMapping("/orders/{orderId}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentByOrderId(
            @PathVariable Long orderId) {
        return ResponseEntity.ok(
                ApiResponse.<PaymentResponse>builder()
                        .data(paymentService.getPaymentByOrderId(orderId))
                        .build()
        );
    }

    @PutMapping("/orders/{orderId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PaymentResponse>> updatePaymentStatus(
            @PathVariable Long orderId,
            @Valid @RequestBody PaymentRequest request) {
        return ResponseEntity.ok(
                ApiResponse.<PaymentResponse>builder()
                        .data(paymentService.updatePaymentStatus(orderId, request))
                        .build()
        );
    }
}
