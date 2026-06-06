package com.quangtruong.techmart.service;

import com.quangtruong.techmart.dto.cart.AddToCartRequest;
import com.quangtruong.techmart.dto.cart.CartResponse;
import com.quangtruong.techmart.dto.cart.UpdateCartItemRequest;
import com.quangtruong.techmart.entity.*;
import com.quangtruong.techmart.exception.AppException;
import com.quangtruong.techmart.exception.ErrorCode;
import com.quangtruong.techmart.mapper.ICartMapper;
import com.quangtruong.techmart.repository.ICartItemRepository;
import com.quangtruong.techmart.repository.ICartRepository;
import com.quangtruong.techmart.repository.IProductRepository;
import com.quangtruong.techmart.repository.UserRepository;
import com.quangtruong.techmart.service.impl.CartService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
	ICartRepository cartRepository;

    @Mock
	ICartItemRepository cartItemRepository;

    @Mock
	IProductRepository productRepository;

    @Mock
    UserRepository userRepository;

    @Mock
	ICartMapper cartMapper;

    @Mock
    Authentication authentication;

    @Mock
    SecurityContext securityContext;

    @InjectMocks
    CartService cartService;

    private User user;
    private Cart cart;
    private Product product;
    private CartItem cartItem;
    private AddToCartRequest addRequest;
    private UpdateCartItemRequest updateRequest;
    private CartResponse cartResponse;

    @BeforeEach
    void setUp() {
        user = User.builder().id(1L).email("user@example.com").build();
        cart = Cart.builder().id(1L).user(user).items(new ArrayList<>()).build();
        product = Product.builder()
                .id(1L)
                .name("Keyboard")
                .price(BigDecimal.valueOf(50.0))
                .stockQuantity(100)
                .status(ProductStatus.ACTIVE)
                .build();
        cartItem = CartItem.builder().id(1L).cart(cart).product(product).quantity(2).priceAtTime(BigDecimal.valueOf(50.0)).build();
        addRequest = AddToCartRequest.builder().productId(1L).quantity(2).build();
        updateRequest = UpdateCartItemRequest.builder().quantity(5).build();
        cartResponse = CartResponse.builder().id(1L).userId(1L).totalPrice(BigDecimal.valueOf(100.0)).build();

        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn("1");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
    }

    @Test
    void getMyCart_Success() {
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));
        when(cartMapper.toCartResponse(cart)).thenReturn(cartResponse);

        CartResponse result = cartService.getMyCart();

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void addToCart_Success_NewItem() {
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(cartItemRepository.findByCartIdAndProductId(1L, 1L)).thenReturn(Optional.empty());
        when(cartItemRepository.save(any(CartItem.class))).thenReturn(cartItem);
        when(cartMapper.toCartResponse(cart)).thenReturn(cartResponse);

        CartResponse result = cartService.addToCart(addRequest);

        assertNotNull(result);
        verify(cartItemRepository, times(1)).save(any(CartItem.class));
    }

    @Test
    void addToCart_ProductInactive_ThrowsProductInactive() {
        product.setStatus(ProductStatus.INACTIVE);
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        AppException exception = assertThrows(AppException.class, () -> cartService.addToCart(addRequest));
        assertEquals(ErrorCode.PRODUCT_INACTIVE, exception.getErrorCode());
    }

    @Test
    void updateCartItem_Success() {
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));
        when(cartItemRepository.findById(1L)).thenReturn(Optional.of(cartItem));
        when(cartItemRepository.save(any(CartItem.class))).thenReturn(cartItem);
        when(cartMapper.toCartResponse(cart)).thenReturn(cartResponse);

        CartResponse result = cartService.updateCartItem(1L, updateRequest);

        assertNotNull(result);
        assertEquals(5, cartItem.getQuantity());
        verify(cartItemRepository, times(1)).save(cartItem);
    }

    @Test
    void removeCartItem_Success() {
        cart.getItems().add(cartItem);
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));
        when(cartItemRepository.findById(1L)).thenReturn(Optional.of(cartItem));
        doNothing().when(cartItemRepository).delete(cartItem);
        when(cartMapper.toCartResponse(cart)).thenReturn(cartResponse);

        CartResponse result = cartService.removeCartItem(1L);

        assertNotNull(result);
        assertFalse(cart.getItems().contains(cartItem));
        verify(cartItemRepository, times(1)).delete(cartItem);
    }
}
