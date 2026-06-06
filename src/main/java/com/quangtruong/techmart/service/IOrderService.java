package com.quangtruong.techmart.service;

import com.quangtruong.techmart.dto.PageResponse;
import com.quangtruong.techmart.dto.order.OrderCreateRequest;
import com.quangtruong.techmart.dto.order.OrderResponse;
import com.quangtruong.techmart.entity.OrderStatus;

public interface IOrderService {
    OrderResponse createOrder(OrderCreateRequest request);
    OrderResponse getOrder(Long id);
    PageResponse<OrderResponse> getMyOrders(int page, int size);
    PageResponse<OrderResponse> getAllOrders(int page, int size);
    OrderResponse updateOrderStatus(Long id, OrderStatus status);
}
