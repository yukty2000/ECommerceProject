package com.interviewprep.ecom_project_be.services;

import com.interviewprep.ecom_project_be.models.*;
import com.interviewprep.ecom_project_be.repositories.CartRepository;
import com.interviewprep.ecom_project_be.repositories.ProductRepository;
import com.interviewprep.ecom_project_be.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock CartRepository cartRepository;
    @Mock UserRepository userRepository;
    @Mock ProductRepository productRepository;

    @InjectMocks CartService cartService;

    private User user;
    private Product product;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        user.setEmail("test@test.com");
        user.setPassword("encoded");
        user.setFirstName("Test");
        user.setLastName("User");
        user.setEnabled(true);

        product = new Product();
        product.setId(1L);
        product.setName("Dell Inspiron");
        product.setPrice(BigDecimal.valueOf(799.99));
        product.setCategory("Laptop");
        product.setAvailable(true);
        product.setQuantity(10);
    }

    // ── getCart ──────────────────────────────────────────────────────────────

    @Test
    @DisplayName("getCart returns mapped items for user")
    void getCart_returnsItemsForUser() {
        CartItem cartItem = new CartItem();
        cartItem.setId(1L);
        cartItem.setUser(user);
        cartItem.setProduct(product);
        cartItem.setQuantity(2);

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(cartRepository.findByUser(user)).thenReturn(List.of(cartItem));

        List<CartItemResponse> result = cartService.getCart("testuser");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getProductId()).isEqualTo(1L);
        assertThat(result.get(0).getQuantity()).isEqualTo(2);
        assertThat(result.get(0).getSubtotal()).isEqualByComparingTo("1599.98");
    }

    @Test
    @DisplayName("getCart returns empty list when cart is empty")
    void getCart_returnsEmptyList() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(cartRepository.findByUser(user)).thenReturn(List.of());

        assertThat(cartService.getCart("testuser")).isEmpty();
    }

    // ── addToCart ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("addToCart adds new item and decrements stock")
    void addToCart_addsNewItemAndDecrementsStock() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(cartRepository.findByUserAndProduct(user, product)).thenReturn(Optional.empty());

        CartItem saved = new CartItem();
        saved.setId(1L);
        saved.setUser(user);
        saved.setProduct(product);
        saved.setQuantity(2);
        when(cartRepository.save(any(CartItem.class))).thenReturn(saved);

        CartItemResponse result = cartService.addToCart("testuser", 1L, 2);

        assertThat(result.getQuantity()).isEqualTo(2);
        assertThat(result.getProductName()).isEqualTo("Dell Inspiron");
        // product stock should have been decremented
        assertThat(product.getQuantity()).isEqualTo(8);
        verify(productRepository).save(product);
    }

    @Test
    @DisplayName("addToCart increments quantity of existing cart item")
    void addToCart_incrementsExistingCartItem() {
        CartItem existing = new CartItem();
        existing.setId(1L);
        existing.setUser(user);
        existing.setProduct(product);
        existing.setQuantity(3);

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(cartRepository.findByUserAndProduct(user, product)).thenReturn(Optional.of(existing));

        CartItem saved = new CartItem();
        saved.setId(1L);
        saved.setUser(user);
        saved.setProduct(product);
        saved.setQuantity(5); // 3 + 2
        when(cartRepository.save(any(CartItem.class))).thenReturn(saved);

        CartItemResponse result = cartService.addToCart("testuser", 1L, 2);

        assertThat(result.getQuantity()).isEqualTo(5);
        assertThat(product.getQuantity()).isEqualTo(8); // 10 - 2
    }

    @Test
    @DisplayName("addToCart throws when product is unavailable")
    void addToCart_throwsWhenProductUnavailable() {
        product.setAvailable(false);
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> cartService.addToCart("testuser", 1L, 1))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("not available");

        verify(cartRepository, never()).save(any());
    }

    @Test
    @DisplayName("addToCart throws when requested quantity exceeds stock")
    void addToCart_throwsWhenInsufficientStock() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product)); // stock = 10
        when(cartRepository.findByUserAndProduct(user, product)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cartService.addToCart("testuser", 1L, 15))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Not enough stock");
    }

    @Test
    @DisplayName("addToCart throws when quantity < 1")
    void addToCart_throwsWhenQuantityIsZero() {
        assertThatThrownBy(() -> cartService.addToCart("testuser", 1L, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("at least 1");
    }

    @Test
    @DisplayName("addToCart throws when user not found")
    void addToCart_throwsWhenUserNotFound() {
        when(userRepository.findByUsername("ghost")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cartService.addToCart("ghost", 1L, 1))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("User not found");
    }

    // ── updateQuantity ────────────────────────────────────────────────────────

    @Test
    @DisplayName("updateQuantity increases and adjusts stock accordingly")
    void updateQuantity_increasesQuantity() {
        CartItem existing = new CartItem();
        existing.setId(1L);
        existing.setUser(user);
        existing.setProduct(product);
        existing.setQuantity(2); // currently 2 in cart, 8 remaining in stock
        product.setQuantity(8);

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(cartRepository.findByUserAndProduct(user, product)).thenReturn(Optional.of(existing));

        CartItem saved = new CartItem();
        saved.setId(1L);
        saved.setUser(user);
        saved.setProduct(product);
        saved.setQuantity(4);
        when(cartRepository.save(any(CartItem.class))).thenReturn(saved);

        CartItemResponse result = cartService.updateQuantity("testuser", 1L, 4);

        assertThat(result.getQuantity()).isEqualTo(4);
        assertThat(product.getQuantity()).isEqualTo(6); // 8 - (4-2)
    }

    @Test
    @DisplayName("updateQuantity decreases and restores stock")
    void updateQuantity_decreasesQuantity() {
        CartItem existing = new CartItem();
        existing.setId(1L);
        existing.setUser(user);
        existing.setProduct(product);
        existing.setQuantity(5);
        product.setQuantity(5);

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(cartRepository.findByUserAndProduct(user, product)).thenReturn(Optional.of(existing));

        CartItem saved = new CartItem();
        saved.setId(1L);
        saved.setUser(user);
        saved.setProduct(product);
        saved.setQuantity(2);
        when(cartRepository.save(any(CartItem.class))).thenReturn(saved);

        cartService.updateQuantity("testuser", 1L, 2);

        assertThat(product.getQuantity()).isEqualTo(8); // 5 - (2-5) = 5+3 = 8
    }

    @Test
    @DisplayName("updateQuantity throws when requested quantity exceeds stock")
    void updateQuantity_throwsWhenInsufficientStock() {
        CartItem existing = new CartItem();
        existing.setUser(user);
        existing.setProduct(product);
        existing.setQuantity(2);
        product.setQuantity(3); // only 3 left in stock

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(cartRepository.findByUserAndProduct(user, product)).thenReturn(Optional.of(existing));

        // requesting 10 total, but only 2+3=5 available
        assertThatThrownBy(() -> cartService.updateQuantity("testuser", 1L, 10))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Not enough stock");
    }

    // ── removeFromCart ────────────────────────────────────────────────────────

    @Test
    @DisplayName("removeFromCart restores stock and deletes item")
    void removeFromCart_restoresStockAndDeletesItem() {
        CartItem existing = new CartItem();
        existing.setId(1L);
        existing.setUser(user);
        existing.setProduct(product);
        existing.setQuantity(3);
        product.setQuantity(7);

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(cartRepository.findByUserAndProduct(user, product)).thenReturn(Optional.of(existing));

        cartService.removeFromCart("testuser", 1L);

        assertThat(product.getQuantity()).isEqualTo(10); // 7 + 3
        verify(productRepository).save(product);
        verify(cartRepository).delete(existing);
    }

    @Test
    @DisplayName("removeFromCart is no-op when item not in cart")
    void removeFromCart_noOpWhenItemAbsent() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(cartRepository.findByUserAndProduct(user, product)).thenReturn(Optional.empty());

        cartService.removeFromCart("testuser", 1L);

        verify(cartRepository, never()).delete(any(CartItem.class));
        verify(productRepository, never()).save(any());
    }

    // ── clearCart ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("clearCart restores stock for all items and clears cart")
    void clearCart_restoresAllStockAndClearsCart() {
        Product product2 = new Product();
        product2.setId(2L);
        product2.setName("MacBook");
        product2.setPrice(BigDecimal.valueOf(1199.99));
        product2.setQuantity(5);

        CartItem item1 = new CartItem();
        item1.setUser(user);
        item1.setProduct(product);
        item1.setQuantity(2);
        product.setQuantity(8);

        CartItem item2 = new CartItem();
        item2.setUser(user);
        item2.setProduct(product2);
        item2.setQuantity(1);

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(cartRepository.findByUser(user)).thenReturn(List.of(item1, item2));

        cartService.clearCart("testuser");

        assertThat(product.getQuantity()).isEqualTo(10);  // 8 + 2
        assertThat(product2.getQuantity()).isEqualTo(6);  // 5 + 1
        verify(productRepository, times(2)).save(any(Product.class));
        verify(cartRepository).deleteByUser(user);
    }
}
