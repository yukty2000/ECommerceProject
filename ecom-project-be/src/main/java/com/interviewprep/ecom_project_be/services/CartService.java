package com.interviewprep.ecom_project_be.services;

import com.interviewprep.ecom_project_be.models.*;
import com.interviewprep.ecom_project_be.repositories.CartRepository;
import com.interviewprep.ecom_project_be.repositories.ProductRepository;
import com.interviewprep.ecom_project_be.repositories.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class CartService {

    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public CartService(CartRepository cartRepository, UserRepository userRepository, ProductRepository productRepository) {
        this.cartRepository = cartRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    public List<CartItemResponse> getCart(String username) {
        User user = getUser(username);
        return cartRepository.findByUser(user).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public CartItemResponse addToCart(String username, Long productId, int quantity) {
        if (quantity < 1) throw new IllegalArgumentException("Quantity must be at least 1");

        User user = getUser(username);
        Product product = getProduct(productId);

        if (!product.isAvailable()) {
            throw new IllegalStateException("Product is not available: " + product.getName());
        }

        int existingCartQty = cartRepository.findByUserAndProduct(user, product)
                .map(CartItem::getQuantity).orElse(0);
        int totalRequested = existingCartQty + quantity;

        if (totalRequested > product.getQuantity()) {
            throw new IllegalStateException("Not enough stock. Available: " + product.getQuantity());
        }

        CartItem item = cartRepository.findByUserAndProduct(user, product)
                .orElseGet(() -> {
                    CartItem newItem = new CartItem();
                    newItem.setUser(user);
                    newItem.setProduct(product);
                    newItem.setQuantity(0);
                    return newItem;
                });

        item.setQuantity(item.getQuantity() + quantity);
        product.setQuantity(product.getQuantity() - quantity);
        productRepository.save(product);
        return toResponse(cartRepository.save(item));
    }

    @Transactional
    public CartItemResponse updateQuantity(String username, Long productId, int quantity) {
        if (quantity < 1) throw new IllegalArgumentException("Quantity must be at least 1");

        User user = getUser(username);
        Product product = getProduct(productId);

        CartItem item = cartRepository.findByUserAndProduct(user, product)
                .orElseThrow(() -> new RuntimeException("Item not found in cart"));

        int diff = quantity - item.getQuantity(); // positive = increase, negative = decrease
        int newStock = product.getQuantity() - diff;
        if (newStock < 0) {
            throw new IllegalStateException("Not enough stock. Available: " + product.getQuantity());
        }

        product.setQuantity(newStock);
        productRepository.save(product);
        item.setQuantity(quantity);
        return toResponse(cartRepository.save(item));
    }

    @Transactional
    public void removeFromCart(String username, Long productId) {
        User user = getUser(username);
        Product product = getProduct(productId);
        cartRepository.findByUserAndProduct(user, product).ifPresent(item -> {
            product.setQuantity(product.getQuantity() + item.getQuantity());
            productRepository.save(product);
            cartRepository.delete(item);
        });
    }

    @Transactional
    public void clearCart(String username) {
        User user = getUser(username);
        List<CartItem> items = cartRepository.findByUser(user);
        for (CartItem item : items) {
            Product product = item.getProduct();
            product.setQuantity(product.getQuantity() + item.getQuantity());
            productRepository.save(product);
        }
        cartRepository.deleteByUser(user);
    }

    private User getUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
    }

    private Product getProduct(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found: " + productId));
    }

    private CartItemResponse toResponse(CartItem item) {
        Product p = item.getProduct();
        BigDecimal subtotal = p.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
        return new CartItemResponse(
                item.getId(),
                p.getId(),
                p.getName(),
                p.getCategory(),
                p.getPrice(),
                item.getQuantity(),
                subtotal,
                p.isAvailable()
        );
    }
}
