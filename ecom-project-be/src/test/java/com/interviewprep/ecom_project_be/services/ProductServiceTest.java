package com.interviewprep.ecom_project_be.services;

import com.interviewprep.ecom_project_be.models.*;
import com.interviewprep.ecom_project_be.repositories.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock ProductRepository productRepository;

    @InjectMocks ProductService productService;

    private Product product;
    private ProductResponse productResponse;

    @BeforeEach
    void setUp() {
        product = new Product();
        product.setId(1L);
        product.setName("Dell Inspiron 15");
        product.setPrice(BigDecimal.valueOf(799.99));
        product.setDescription("15-inch laptop with 16GB RAM");
        product.setBrand("Dell");
        product.setCategory("Laptop");
        product.setAvailable(true);
        product.setQuantity(12);

        productResponse = new ProductResponse();
        productResponse.setId(1L);
        productResponse.setName("Dell Inspiron 15");
        productResponse.setPrice(BigDecimal.valueOf(799.99));
    }

    // ── getAllProducts ────────────────────────────────────────────────────────

    @Test
    @DisplayName("getAllProducts returns all products")
    void getAllProducts_returnsAll() {
        when(productRepository.findAll()).thenReturn(List.of(product));

        List<Product> result = productService.getAllProducts();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Dell Inspiron 15");
    }

    @Test
    @DisplayName("getAllProductsWithoutImages returns DTO list")
    void getAllProductsWithoutImages_returnsDtoList() {
        when(productRepository.findAllProductsWithoutImages()).thenReturn(List.of(productResponse));

        List<ProductResponse> result = productService.getAllProductsWithoutImages();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getId()).isEqualTo(1L);
    }

    // ── getProductById ────────────────────────────────────────────────────────

    @Test
    @DisplayName("getProductById returns product when found")
    void getProductById_returnsProduct() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        Optional<Product> result = productService.getProductById(1L);

        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("Dell Inspiron 15");
    }

    @Test
    @DisplayName("getProductById returns empty when not found")
    void getProductById_returnsEmptyWhenNotFound() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Product> result = productService.getProductById(99L);

        assertThat(result).isEmpty();
    }

    // ── createProduct ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("createProduct saves and returns product")
    void createProduct_success() throws Exception {
        MockMultipartFile image = new MockMultipartFile(
                "imageFile", "test.jpg", "image/jpeg", "fake-image-bytes".getBytes());

        ProductCreateRequest request = new ProductCreateRequest();
        request.setName("New Laptop");
        request.setPrice(BigDecimal.valueOf(999.99));
        request.setDescription("A new laptop");
        request.setBrand("Lenovo");
        request.setCategory("Laptop");
        request.setQuantity(5);
        request.setImageFile(image);

        when(productRepository.save(any(Product.class))).thenAnswer(inv -> {
            Product p = inv.getArgument(0);
            p.setId(100L);
            return p;
        });

        Product result = productService.createProduct(request);

        assertThat(result.getName()).isEqualTo("New Laptop");
        assertThat(result.isAvailable()).isTrue();
        assertThat(result.getImageType()).isEqualTo("image/jpeg");
        verify(productRepository).save(any(Product.class));
    }

    @Test
    @DisplayName("createProduct throws when no image provided")
    void createProduct_throwsWhenNoImage() {
        ProductCreateRequest request = new ProductCreateRequest();
        request.setName("Laptop");
        request.setPrice(BigDecimal.ONE);
        request.setImageFile(null);

        assertThatThrownBy(() -> productService.createProduct(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Image file is required");
    }

    @Test
    @DisplayName("createProduct throws when file type is not an image")
    void createProduct_throwsWhenNotImageType() {
        MockMultipartFile pdf = new MockMultipartFile(
                "imageFile", "doc.pdf", "application/pdf", "data".getBytes());

        ProductCreateRequest request = new ProductCreateRequest();
        request.setName("Laptop");
        request.setPrice(BigDecimal.ONE);
        request.setDescription("desc");
        request.setBrand("Brand");
        request.setCategory("Cat");
        request.setQuantity(1);
        request.setImageFile(pdf);

        assertThatThrownBy(() -> productService.createProduct(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Only image files");
    }

    @Test
    @DisplayName("createProduct throws when file exceeds 5MB")
    void createProduct_throwsWhenFileTooLarge() {
        byte[] bigData = new byte[6 * 1024 * 1024]; // 6 MB
        MockMultipartFile largeImage = new MockMultipartFile(
                "imageFile", "big.jpg", "image/jpeg", bigData);

        ProductCreateRequest request = new ProductCreateRequest();
        request.setName("Laptop");
        request.setPrice(BigDecimal.ONE);
        request.setDescription("desc");
        request.setBrand("Brand");
        request.setCategory("Cat");
        request.setQuantity(1);
        request.setImageFile(largeImage);

        assertThatThrownBy(() -> productService.createProduct(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("5MB");
    }

    // ── deleteProduct ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("deleteProduct deletes when product exists")
    void deleteProduct_success() {
        when(productRepository.existsById(1L)).thenReturn(true);

        productService.deleteProduct(1L);

        verify(productRepository).deleteById(1L);
    }

    @Test
    @DisplayName("deleteProduct throws when product not found")
    void deleteProduct_throwsWhenNotFound() {
        when(productRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> productService.deleteProduct(99L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Product not found");
    }
}
