package com.quangtruong.techmart.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.quangtruong.techmart.dto.PageResponse;
import com.quangtruong.techmart.dto.order.OrderCreateRequest;
import com.quangtruong.techmart.dto.order.OrderResponse;
import com.quangtruong.techmart.dto.order.OrderStatusUpdateRequest;
import com.quangtruong.techmart.entity.OrderStatus;
import com.quangtruong.techmart.entity.PaymentMethod;
import com.quangtruong.techmart.service.IOrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)
@Import(com.quangtruong.techmart.config.SecurityConfig.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private IOrderService orderService;

    @Test
    void createOrder_Customer_Success() throws Exception {
        OrderCreateRequest request = OrderCreateRequest.builder()
                .shippingAddress("123 Street")
                .phone("0987654321")
                .paymentMethod(PaymentMethod.COD)
                .build();
        OrderResponse response = OrderResponse.builder()
                .id(1L)
                .userId(2L)
                .totalAmount(BigDecimal.valueOf(100.00))
                .status(OrderStatus.PENDING)
                .shippingAddress("123 Street")
                .phone("0987654321")
                .build();

        when(orderService.createOrder(any(OrderCreateRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .with(jwt().jwt(j -> j.subject("2"))
                                .authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_CUSTOMER"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.shippingAddress").value("123 Street"))
                .andExpect(jsonPath("$.data.status").value("PENDING"));
    }

    @Test
    void createOrder_ValidationError_BadRequest() throws Exception {
        OrderCreateRequest request = OrderCreateRequest.builder()
                .shippingAddress("") // Invalid
                .phone("")
                .paymentMethod(null)
                .build();

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .with(jwt().jwt(j -> j.subject("2"))
                                .authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_CUSTOMER"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getOrder_Customer_Success() throws Exception {
        OrderResponse response = OrderResponse.builder()
                .id(1L)
                .userId(2L)
                .status(OrderStatus.PENDING)
                .build();

        when(orderService.getOrder(1L)).thenReturn(response);

        mockMvc.perform(get("/api/orders/1")
                        .with(jwt().jwt(j -> j.subject("2"))
                                .authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_CUSTOMER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1L));
    }

    @Test
    void getMyOrders_Customer_Success() throws Exception {
        OrderResponse response = OrderResponse.builder().id(1L).build();
        PageResponse<OrderResponse> pageResponse = new PageResponse<>();
        pageResponse.setContent(Collections.singletonList(response));

        when(orderService.getMyOrders(anyInt(), anyInt())).thenReturn(pageResponse);

        mockMvc.perform(get("/api/orders/my-orders")
                        .param("page", "1")
                        .param("size", "10")
                        .with(jwt().jwt(j -> j.subject("2"))
                                .authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_CUSTOMER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].id").value(1L));
    }

    @Test
    void getAllOrders_Admin_Success() throws Exception {
        OrderResponse response = OrderResponse.builder().id(1L).build();
        PageResponse<OrderResponse> pageResponse = new PageResponse<>();
        pageResponse.setContent(Collections.singletonList(response));

        when(orderService.getAllOrders(anyInt(), anyInt())).thenReturn(pageResponse);

        mockMvc.perform(get("/api/orders")
                        .param("page", "1")
                        .param("size", "10")
                        .with(jwt().jwt(j -> j.subject("1"))
                                .authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].id").value(1L));
    }

    @Test
    void getAllOrders_Customer_Forbidden() throws Exception {
        mockMvc.perform(get("/api/orders")
                        .with(jwt().jwt(j -> j.subject("2"))
                                .authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_CUSTOMER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void updateOrderStatus_Admin_Success() throws Exception {
        OrderStatusUpdateRequest request = OrderStatusUpdateRequest.builder()
                .status(OrderStatus.CONFIRMED)
                .build();
        OrderResponse response = OrderResponse.builder()
                .id(1L)
                .status(OrderStatus.CONFIRMED)
                .build();

        when(orderService.updateOrderStatus(eq(1L), any(OrderStatus.class))).thenReturn(response);

        mockMvc.perform(put("/api/orders/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .with(jwt().jwt(j -> j.subject("1"))
                                .authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("CONFIRMED"));
    }

    @Test
    void updateOrderStatus_Customer_Forbidden() throws Exception {
        OrderStatusUpdateRequest request = OrderStatusUpdateRequest.builder().status(OrderStatus.CONFIRMED).build();

        mockMvc.perform(put("/api/orders/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .with(jwt().jwt(j -> j.subject("2"))
                                .authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_CUSTOMER"))))
                .andExpect(status().isForbidden());
    }
}
