package com.interviewprep.ecom_project_be.services;

import com.interviewprep.ecom_project_be.models.Product;
import com.interviewprep.ecom_project_be.models.ProductCreateRequest;
import com.interviewprep.ecom_project_be.models.ProductResponse;
import com.interviewprep.ecom_project_be.models.ProductSearchResponse;
import com.interviewprep.ecom_project_be.models.ProductUpdateRequest;
import com.interviewprep.ecom_project_be.repositories.ProductRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Date;
import java.math.BigDecimal;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    public List<ProductResponse> getAllProductsWithoutImages() {
        return productRepository.findAllProductsWithoutImages();
    }

    public Optional<ProductResponse> getProductByIdWithoutImages(Long id) {
        return productRepository.findProductByIdWithoutImages(id);
    }

    public Optional<Product> getProductWithImage(Long id) {
        return productRepository.findById(id);
    }

    public Product createProduct(ProductCreateRequest request) throws IOException {
        // Validate file
        if (request.getImageFile() == null || request.getImageFile().isEmpty()) {
            throw new IllegalArgumentException("Image file is required");
        }
        
        MultipartFile imageFile = request.getImageFile();
        
        // Validate file size (5MB)
        long maxFileSize = 5 * 1024 * 1024;
        if (imageFile.getSize() > maxFileSize) {
            throw new IllegalArgumentException("File size exceeds 5MB limit");
        }
        
        // Validate file type
        String contentType = imageFile.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("Only image files are allowed");
        }
        
        // Create product entity
        Product product = new Product();
        product.setName(request.getName());
        product.setPrice(request.getPrice());
        product.setDescription(request.getDescription());
        product.setBrand(request.getBrand());
        product.setCategory(request.getCategory());
        product.setQuantity(request.getQuantity());
        product.setImageFileName(imageFile.getOriginalFilename());
        product.setImageType(contentType);
        product.setImageData(imageFile.getBytes());
        product.setAvailable(true);
        product.setReleaseDate(new Date());
        return productRepository.save(product);
    }

    public Product updateProduct(Long id, ProductUpdateRequest request) throws IOException {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found with id: " + id));
        
        // Update basic fields
        product.setName(request.getName());
        product.setPrice(request.getPrice());
        product.setDescription(request.getDescription());
        product.setBrand(request.getBrand());
        product.setCategory(request.getCategory());
        product.setQuantity(request.getQuantity());
        
        // Update image only if provided
        if (request.getImageFile() != null && !request.getImageFile().isEmpty()) {
            MultipartFile imageFile = request.getImageFile();
            
            // Validate file size (5MB)
            long maxFileSize = 5 * 1024 * 1024;
            if (imageFile.getSize() > maxFileSize) {
                throw new IllegalArgumentException("File size exceeds 5MB limit");
            }
            
            // Validate file type
            String contentType = imageFile.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                throw new IllegalArgumentException("Only image files are allowed");
            }
            
            product.setImageFileName(imageFile.getOriginalFilename());
            product.setImageType(contentType);
            product.setImageData(imageFile.getBytes());
        }
        
        return productRepository.save(product);
    }

    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new IllegalArgumentException("Product not found with id: " + id);
        }
        productRepository.deleteById(id);
    }

    public List<ProductSearchResponse> searchProducts(String query) {
        if (query == null || query.trim().isEmpty()) {
            throw new IllegalArgumentException("Search query cannot be empty");
        }
        
        String trimmedQuery = query.trim();
        List<Map<String, Object>> results;
        
        try {
            // Try FULLTEXT search first (H2 FULLTEXT backend)
            results = productRepository.searchProductsFulltext(trimmedQuery);
            log.info("FULLTEXT search successful for query: {}", trimmedQuery);
        } catch (Exception e) {
            // Fallback to LIKE-based search if FULLTEXT fails
            log.warn("FULLTEXT search failed, using LIKE-based fallback for query: {} - Error: {}", trimmedQuery, e.getMessage());
            results = productRepository.searchProductsFallback(trimmedQuery);
        }
        
        return results.stream().map(row -> new ProductSearchResponse(
            ((Number) row.get("id")).longValue(),
            (String) row.get("name")
        )).collect(Collectors.toList());
    }
}
