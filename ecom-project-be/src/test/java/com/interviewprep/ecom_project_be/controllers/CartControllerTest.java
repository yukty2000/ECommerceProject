package com.interviewprep.ecom_project_be.controllers;

import com.interviewprep.ecom_project_be.models.CartItemResponse;
import com.interviewprep.ecom_project_be.services.CartService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartControllerTest {

    @Mock CartService cartService;
    @InjectMocks CartController cartController;

    private CartItemResponse sampleItem;

    @BeforeEach
    void setUp() {
        // Set a mock authenticated user in the security context
        var auth = new UsernamePasswordAuthenticationToken("admin", null, List.of());
        SecurityContextHolder.getContext().setAuthentication(auth);

        sampleItem = new CartItemResponse(
                1L, 1L, "Dell Inspiron 15", "Laptop",
                BigDecimal.valueOf(799.99), 2,
                BigDecimal.valueOf(1599.98), true);
    }

    // ── getCart ───────────────────────────────────────────────────────────────

    @Test
    @DisplayName("getCart returns 200 with list of items")
    void getCart_returns200WithItems() {
        when(cartService.getCart("admin")).thenReturn(List.of(sampleItem));

        ResponseEntity<List<CartItemResponse>> response = cartController.getCart();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(1);
        assertThat(response.getBody().get(0).getProductName()).isEqualTo("Dell Inspiron 15");
    }

    @Test
    @DisplayName("getCart returns empty list when cart is empty")
    void getCart_returnsEmptyList() {
        when(cartService.getCart("admin")).thenReturn(List.of());

        ResponseEntity<List<CartItemResponse>> response = cartController.getCart();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEmpty();
    }

    // ── addToCart ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("addToCart returns 200 with added item")
    void addToCart_returns200WithItem() {
        when(cartService.addToCart("admin", 1L, 2)).thenReturn(sampleItem);

        ResponseEntity<?> response = cartController.addToCart(
                Map.of("productId", 1, "quantity", 2));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(sampleItem);
    }

    @Test
    @DisplayName("addToCart returns 400 when product is unavailable")
    void addToCart_returns400WhenProductUnavailable() {
        when(cartService.addToCart("admin", 10L, 1))
                .thenThrow(new IllegalStateException("Product is not available: Levi's Jacket"));

        ResponseEntity<?> response = cartController.addToCart(
                Map.of("productId", 10, "quantity", 1));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().toString()).contains("Product is not available");
    }

    @Test
    @DisplayName("addToCart returns 400 when stock is insufficient")
    void addToCart_returns400WhenInsufficientStock() {
        when(cartService.addToCart("admin", 1L, 100))
                .thenThrow(new IllegalStateException("Not enough stock. Available: 10"));

        ResponseEntity<?> response = cartController.addToCart(
                Map.of("productId", 1, "quantity", 100));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    // ── updateQuantity ────────────────────────────────────────────────────────

    @Test
    @DisplayName("updateQuantity returns 200 with updated item")
    void updateQuantity_returns200() {
        CartItemResponse updated = new CartItemResponse(
                1L, 1L, "Dell Inspiron 15", "Laptop",
                BigDecimal.valueOf(799.99), 5,
                BigDecimal.valueOf(3999.95), true);
        when(cartService.updateQuantity("admin", 1L, 5)).thenReturn(updated);

        ResponseEntity<?> response = cartController.updateQuantity(1L, Map.of("quantity", 5));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        CartItemResponse body = (CartItemResponse) response.getBody();
        assertThat(body.getQuantity()).isEqualTo(5);
    }

    @Test
    @DisplayName("updateQuantity returns 400 when stock is insufficient")
    void updateQuantity_returns400WhenInsufficientStock() {
        when(cartService.updateQuantity("admin", 1L, 50))
                .thenThrow(new IllegalStateException("Not enough stock. Available: 3"));

        ResponseEntity<?> response = cartController.updateQuantity(1L, Map.of("quantity", 50));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    // ── removeFromCart ────────────────────────────────────────────────────────

    @Test
    @DisplayName("removeFromCart returns 204 and delegates to service")
    void removeFromCart_returns204() {
        doNothing().when(cartService).removeFromCart("admin", 1L);

        ResponseEntity<Void> response = cartController.removeFromCart(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        verify(cartService).removeFromCart("admin", 1L);
    }

    // ── clearCart ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("clearCart returns 204 and delegates to service")
    void clearCart_returns204() {
        doNothing().when(cartService).clearCart("admin");

        ResponseEntity<Void> response = cartController.clearCart();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        verify(cartService).clearCart("admin");
    }
}
