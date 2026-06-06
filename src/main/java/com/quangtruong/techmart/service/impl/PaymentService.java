package com.quangtruong.techmart.service.impl;

import com.quangtruong.techmart.dto.payment.PaymentRequest;
import com.quangtruong.techmart.dto.payment.PaymentResponse;
import com.quangtruong.techmart.entity.Order;
import com.quangtruong.techmart.entity.OrderStatus;
import com.quangtruong.techmart.entity.Payment;
import com.quangtruong.techmart.entity.PaymentStatus;
import com.quangtruong.techmart.exception.AppException;
import com.quangtruong.techmart.exception.ErrorCode;
import com.quangtruong.techmart.mapper.IPaymentMapper;
import com.quangtruong.techmart.repository.IOrderRepository;
import com.quangtruong.techmart.repository.IPaymentRepository;
import com.quangtruong.techmart.service.IPaymentService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PaymentService implements IPaymentService {

    IPaymentRepository paymentRepository;
    IOrderRepository orderRepository;
    IPaymentMapper paymentMapper;

    @Override
    public PaymentResponse getPaymentByOrderId(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin && !order.getUser().getId().toString().equals(authentication.getName())) {
            throw new AppException(ErrorCode.ACCESS_DENIED);
        }

        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new AppException(ErrorCode.PAYMENT_NOT_FOUND));

        return paymentMapper.toPaymentResponse(payment);
    }

    @Override
    @Transactional
    public PaymentResponse updatePaymentStatus(Long orderId, PaymentRequest request) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));

        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new AppException(ErrorCode.PAYMENT_NOT_FOUND));

        payment.setPaymentStatus(request.getPaymentStatus());
        if (request.getTransactionId() != null) {
            payment.setTransactionId(request.getTransactionId());
        }

        // If payment status is marked PAID, confirm the order status automatically
        if (request.getPaymentStatus() == PaymentStatus.PAID && order.getStatus() == OrderStatus.PENDING) {
            order.setStatus(OrderStatus.CONFIRMED);
            orderRepository.save(order);
        }

        return paymentMapper.toPaymentResponse(paymentRepository.save(payment));
    }
}
