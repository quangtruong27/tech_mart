package com.quangtruong.techmart.service;

import com.quangtruong.techmart.dto.order.OrderCreateRequest;
import com.quangtruong.techmart.dto.order.OrderResponse;
import com.quangtruong.techmart.entity.*;
import com.quangtruong.techmart.exception.AppException;
import com.quangtruong.techmart.exception.ErrorCode;
import com.quangtruong.techmart.mapper.IOrderMapper;
import com.quangtruong.techmart.repository.ICartRepository;
import com.quangtruong.techmart.repository.IOrderRepository;
import com.quangtruong.techmart.repository.IProductRepository;
import com.quangtruong.techmart.repository.UserRepository;
import com.quangtruong.techmart.service.impl.OrderService;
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
import java.util.ArrayList;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
	IOrderRepository orderRepository;

    @Mock
	ICartRepository cartRepository;

    @Mock
	IProductRepository productRepository;

    @Mock
    UserRepository userRepository;

    @Mock
	IOrderMapper orderMapper;

    @Mock
    Authentication authentication;

    @Mock
    SecurityContext securityContext;

    @InjectMocks
    OrderService orderService;

    private User user;
    private Cart cart;
    private Product product;
    private CartItem cartItem;
    private Order order;
    private OrderCreateRequest createRequest;
    private OrderResponse orderResponse;

    @BeforeEach
    void setUp() {
        user = User.builder().id(1L).email("user@example.com").fullName("Test User").build();
        cart = Cart.builder().id(1L).user(user).items(new ArrayList<>()).build();
        product = Product.builder()
                .id(1L)
                .name("Keyboard")
                .price(BigDecimal.valueOf(50.0))
                .stockQuantity(100)
                .status(ProductStatus.ACTIVE)
                .build();
        cartItem = CartItem.builder().id(1L).cart(cart).product(product).quantity(2).priceAtTime(BigDecimal.valueOf(50.0)).build();
        cart.getItems().add(cartItem);

        order = Order.builder()
                .id(1L)
                .user(user)
                .shippingAddress("Hanoi")
                .phone("0123456789")
                .status(OrderStatus.PENDING)
                .totalAmount(BigDecimal.valueOf(100.0))
                .items(new ArrayList<>())
                .build();

        createRequest = OrderCreateRequest.builder()
                .shippingAddress("Hanoi")
                .phone("0123456789")
                .paymentMethod(PaymentMethod.COD)
                .build();

        orderResponse = OrderResponse.builder()
                .id(1L)
                .userId(1L)
                .userFullName("Test User")
                .shippingAddress("Hanoi")
                .phone("0123456789")
                .status(OrderStatus.PENDING)
                .totalAmount(BigDecimal.valueOf(100.0))
                .build();

        SecurityContextHolder.setContext(securityContext);
        lenient().when(securityContext.getAuthentication()).thenReturn(authentication);
        lenient().when(authentication.isAuthenticated()).thenReturn(true);
        lenient().when(authentication.getName()).thenReturn("1");
        lenient().when(userRepository.findById(1L)).thenReturn(Optional.of(user));
    }

    @Test
    void createOrder_Success() {
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));
        when(productRepository.save(any(Product.class))).thenReturn(product);
        when(orderRepository.save(any(Order.class))).thenReturn(order);
        when(cartRepository.save(any(Cart.class))).thenReturn(cart);
        when(orderMapper.toOrderResponse(any(Order.class))).thenReturn(orderResponse);

        OrderResponse result = orderService.createOrder(createRequest);

        assertNotNull(result);
        assertEquals(OrderStatus.PENDING, result.getStatus());
        assertEquals(98, product.getStockQuantity()); // verified stock subtraction
        assertTrue(cart.getItems().isEmpty()); // verified cart cleared
    }

    @Test
    void createOrder_CartEmpty_ThrowsCartItemNotFound() {
        cart.getItems().clear();
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));

        AppException exception = assertThrows(AppException.class, () -> orderService.createOrder(createRequest));
        assertEquals(ErrorCode.CART_ITEM_NOT_FOUND, exception.getErrorCode());
    }

    @Test
    void createOrder_InsufficientStock_ThrowsInsufficientStock() {
        product.setStockQuantity(1); // Only 1 in stock, but request needs 2
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));

        AppException exception = assertThrows(AppException.class, () -> orderService.createOrder(createRequest));
        assertEquals(ErrorCode.INSUFFICIENT_STOCK, exception.getErrorCode());
    }

    @Test
    void getOrder_OwnerCustomer_Success() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        doReturn(Collections.singletonList(new SimpleGrantedAuthority("ROLE_CUSTOMER")))
                .when(authentication).getAuthorities();
        when(orderMapper.toOrderResponse(order)).thenReturn(orderResponse);

        OrderResponse result = orderService.getOrder(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void getOrder_NonOwnerCustomer_ThrowsAccessDenied() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        doReturn(Collections.singletonList(new SimpleGrantedAuthority("ROLE_CUSTOMER")))
                .when(authentication).getAuthorities();
        when(authentication.getName()).thenReturn("2"); // Different user ID

        AppException exception = assertThrows(AppException.class, () -> orderService.getOrder(1L));
        assertEquals(ErrorCode.ACCESS_DENIED, exception.getErrorCode());
    }

    @Test
    void getOrder_AdminUser_Success() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        doReturn(Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .when(authentication).getAuthorities();
        when(orderMapper.toOrderResponse(order)).thenReturn(orderResponse);

        OrderResponse result = orderService.getOrder(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void updateOrderStatus_Success() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenReturn(order);
        when(orderMapper.toOrderResponse(order)).thenReturn(orderResponse);

        OrderResponse result = orderService.updateOrderStatus(1L, OrderStatus.CONFIRMED);

        assertNotNull(result);
        assertEquals(OrderStatus.CONFIRMED, order.getStatus());
    }
}
