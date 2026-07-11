package com.interviewprep.ecom_project_be.controllers;

import com.interviewprep.ecom_project_be.models.Product;
import com.interviewprep.ecom_project_be.models.ProductResponse;
import com.interviewprep.ecom_project_be.services.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductControllerTest {

    @Mock ProductService productService;
    @InjectMocks ProductController productController;

    private ProductResponse productResponse;
    private Product product;

    @BeforeEach
    void setUp() {
        productResponse = new ProductResponse();
        productResponse.setId(1L);
        productResponse.setName("Dell Inspiron 15");
        productResponse.setPrice(BigDecimal.valueOf(799.99));
        productResponse.setBrand("Dell");
        productResponse.setCategory("Laptop");
        productResponse.setAvailable(true);
        productResponse.setQuantity(12);

        product = new Product();
        product.setId(1L);
        product.setName("Dell Inspiron 15");
        product.setPrice(BigDecimal.valueOf(799.99));
        product.setImageData("img".getBytes());
        product.setImageType("image/jpeg");
    }

    // ── GET /api/products ─────────────────────────────────────────────────────

    @Test
    @DisplayName("getAllProducts returns 200 with product list")
    void getAllProducts_returns200WithList() {
        when(productService.getAllProductsWithoutImages()).thenReturn(List.of(productResponse));

        ResponseEntity<List<ProductResponse>> response = productController.getAllProducts();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(1);
        assertThat(response.getBody().get(0).getName()).isEqualTo("Dell Inspiron 15");
    }

    @Test
    @DisplayName("getAllProducts returns 200 with empty list")
    void getAllProducts_returnsEmptyList() {
        when(productService.getAllProductsWithoutImages()).thenReturn(List.of());

        ResponseEntity<List<ProductResponse>> response = productController.getAllProducts();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEmpty();
    }

    // ── GET /api/products/{id} ────────────────────────────────────────────────

    @Test
    @DisplayName("getProductById returns 200 when found")
    void getProductById_returns200() {
        when(productService.getProductByIdWithoutImages(1L)).thenReturn(Optional.of(productResponse));

        ResponseEntity<ProductResponse> response = productController.getProductById(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("getProductById returns 404 when not found")
    void getProductById_returns404WhenNotFound() {
        when(productService.getProductByIdWithoutImages(99L)).thenReturn(Optional.empty());

        ResponseEntity<ProductResponse> response = productController.getProductById(99L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    // ── GET /api/products/{id}/image ──────────────────────────────────────────

    @Test
    @DisplayName("getProductImage returns 200 with bytes")
    void getProductImage_returns200() {
        when(productService.getProductWithImage(1L)).thenReturn(Optional.of(product));

        ResponseEntity<byte[]> response = productController.getProductImage(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotEmpty();
        assertThat(response.getHeaders().getContentType().toString()).isEqualTo("image/jpeg");
    }

    @Test
    @DisplayName("getProductImage returns 404 when product has no image data")
    void getProductImage_returns404WhenNoImageData() {
        product.setImageData(null);
        when(productService.getProductWithImage(1L)).thenReturn(Optional.of(product));

        ResponseEntity<byte[]> response = productController.getProductImage(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    @DisplayName("getProductImage returns 404 when product not found")
    void getProductImage_returns404WhenProductNotFound() {
        when(productService.getProductWithImage(99L)).thenReturn(Optional.empty());

        ResponseEntity<byte[]> response = productController.getProductImage(99L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    // ── DELETE /api/products/{id} ─────────────────────────────────────────────

    @Test
    @DisplayName("deleteProduct returns 200 when product is deleted")
    void deleteProduct_returns200() {
        doNothing().when(productService).deleteProduct(1L);

        ResponseEntity<?> response = productController.deleteProduct(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        verify(productService).deleteProduct(1L);
    }

    @Test
    @DisplayName("deleteProduct returns 404 when product not found")
    void deleteProduct_returns404WhenNotFound() {
        doThrow(new IllegalArgumentException("Product not found with id: 99"))
                .when(productService).deleteProduct(99L);

        ResponseEntity<?> response = productController.deleteProduct(99L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}
