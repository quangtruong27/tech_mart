package com.quangtruong.techmart.service;

import com.quangtruong.techmart.dto.payment.PaymentRequest;
import com.quangtruong.techmart.dto.payment.PaymentResponse;
import com.quangtruong.techmart.entity.*;
import com.quangtruong.techmart.exception.AppException;
import com.quangtruong.techmart.exception.ErrorCode;
import com.quangtruong.techmart.mapper.IPaymentMapper;
import com.quangtruong.techmart.repository.IOrderRepository;
import com.quangtruong.techmart.repository.IPaymentRepository;
import com.quangtruong.techmart.service.impl.PaymentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
	IPaymentRepository paymentRepository;

    @Mock
	IOrderRepository orderRepository;

    @Mock
	IPaymentMapper paymentMapper;

    @Mock
    Authentication authentication;

    @Mock
    SecurityContext securityContext;

    @InjectMocks
    PaymentService paymentService;

    private User user;
    private Order order;
    private Payment payment;
    private PaymentRequest paymentRequest;
    private PaymentResponse paymentResponse;

    @BeforeEach
    void setUp() {
        user = User.builder().id(1L).email("user@example.com").build();
        order = Order.builder()
                .id(1L)
                .user(user)
                .status(OrderStatus.PENDING)
                .totalAmount(BigDecimal.valueOf(100.0))
                .build();
        payment = Payment.builder()
                .id(1L)
                .order(order)
                .paymentMethod(PaymentMethod.COD)
                .paymentStatus(PaymentStatus.UNPAID)
                .amount(BigDecimal.valueOf(100.0))
                .build();

        paymentRequest = PaymentRequest.builder()
                .paymentStatus(PaymentStatus.PAID)
                .transactionId("TXN12345")
                .build();

        paymentResponse = PaymentResponse.builder()
                .id(1L)
                .orderId(1L)
                .paymentMethod(PaymentMethod.COD)
                .paymentStatus(PaymentStatus.PAID)
                .amount(BigDecimal.valueOf(100.0))
                .transactionId("TXN12345")
                .build();

        SecurityContextHolder.setContext(securityContext);
        lenient().when(securityContext.getAuthentication()).thenReturn(authentication);
        lenient().when(authentication.isAuthenticated()).thenReturn(true);
        lenient().when(authentication.getName()).thenReturn("1");
    }

    @Test
    void getPaymentByOrderId_OwnerCustomer_Success() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        doReturn(Collections.singletonList(new SimpleGrantedAuthority("ROLE_CUSTOMER")))
                .when(authentication).getAuthorities();
        when(paymentRepository.findByOrderId(1L)).thenReturn(Optional.of(payment));
        when(paymentMapper.toPaymentResponse(payment)).thenReturn(paymentResponse);

        PaymentResponse result = paymentService.getPaymentByOrderId(1L);

        assertNotNull(result);
        assertEquals(PaymentStatus.PAID, result.getPaymentStatus());
    }

    @Test
    void getPaymentByOrderId_NonOwnerCustomer_ThrowsAccessDenied() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        doReturn(Collections.singletonList(new SimpleGrantedAuthority("ROLE_CUSTOMER")))
                .when(authentication).getAuthorities();
        when(authentication.getName()).thenReturn("2"); // Different user ID

        AppException exception = assertThrows(AppException.class, () -> paymentService.getPaymentByOrderId(1L));
        assertEquals(ErrorCode.ACCESS_DENIED, exception.getErrorCode());
    }

    @Test
    void updatePaymentStatus_Paid_UpdatesOrderStatusToConfirmed() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(paymentRepository.findByOrderId(1L)).thenReturn(Optional.of(payment));
        when(orderRepository.save(any(Order.class))).thenReturn(order);
        when(paymentRepository.save(any(Payment.class))).thenReturn(payment);
        when(paymentMapper.toPaymentResponse(payment)).thenReturn(paymentResponse);

        PaymentResponse result = paymentService.updatePaymentStatus(1L, paymentRequest);

        assertNotNull(result);
        assertEquals(OrderStatus.CONFIRMED, order.getStatus()); // verified auto confirm order
        verify(orderRepository, times(1)).save(order);
        verify(paymentRepository, times(1)).save(payment);
    }
}
