package com.quangtruong.techmart.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.quangtruong.techmart.dto.payment.PaymentRequest;
import com.quangtruong.techmart.dto.payment.PaymentResponse;
import com.quangtruong.techmart.entity.PaymentMethod;
import com.quangtruong.techmart.entity.PaymentStatus;
import com.quangtruong.techmart.service.IPaymentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PaymentController.class)
@Import(com.quangtruong.techmart.config.SecurityConfig.class)
class PaymentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private IPaymentService paymentService;

    @Test
    void getPaymentByOrderId_Customer_Success() throws Exception {
        PaymentResponse response = PaymentResponse.builder()
                .id(1L)
                .orderId(1L)
                .paymentMethod(PaymentMethod.BANK_TRANSFER)
                .paymentStatus(PaymentStatus.PAID)
                .amount(BigDecimal.valueOf(350.00))
                .transactionId("TXN123")
                .build();

        when(paymentService.getPaymentByOrderId(1L)).thenReturn(response);

        mockMvc.perform(get("/api/payments/orders/1")
                        .with(jwt().jwt(j -> j.subject("2"))
                                .authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_CUSTOMER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.transactionId").value("TXN123"))
                .andExpect(jsonPath("$.data.paymentStatus").value("PAID"));
    }

    @Test
    void updatePaymentStatus_Admin_Success() throws Exception {
        PaymentRequest request = PaymentRequest.builder()
                .paymentStatus(PaymentStatus.PAID)
                .transactionId("TXN_UPDATED")
                .build();
        PaymentResponse response = PaymentResponse.builder()
                .id(1L)
                .orderId(1L)
                .paymentStatus(PaymentStatus.PAID)
                .transactionId("TXN_UPDATED")
                .build();

        when(paymentService.updatePaymentStatus(eq(1L), any(PaymentRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/payments/orders/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .with(jwt().jwt(j -> j.subject("1"))
                                .authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.paymentStatus").value("PAID"))
                .andExpect(jsonPath("$.data.transactionId").value("TXN_UPDATED"));
    }

    @Test
    void updatePaymentStatus_Customer_Forbidden() throws Exception {
        PaymentRequest request = PaymentRequest.builder()
                .paymentStatus(PaymentStatus.PAID)
                .build();

        mockMvc.perform(put("/api/payments/orders/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .with(jwt().jwt(j -> j.subject("2"))
                                .authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_CUSTOMER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void updatePaymentStatus_ValidationError_BadRequest() throws Exception {
        PaymentRequest request = PaymentRequest.builder()
                .paymentStatus(null) // Invalid
                .build();

        mockMvc.perform(put("/api/payments/orders/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .with(jwt().jwt(j -> j.subject("1"))
                                .authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isBadRequest());
    }
}
