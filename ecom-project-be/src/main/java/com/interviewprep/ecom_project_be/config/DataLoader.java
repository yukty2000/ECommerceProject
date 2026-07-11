package com.interviewprep.ecom_project_be.config;

import com.interviewprep.ecom_project_be.models.Product;
import com.interviewprep.ecom_project_be.repositories.ProductRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Component
@Slf4j
public class DataLoader implements ApplicationRunner {

    private final ProductRepository productRepository;

    public DataLoader(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        log.info("Starting DataLoader to populate image bytes...");
        
        List<Product> products = productRepository.findAll();
        
        for (Product product : products) {
            // Only load image if it has a filename but no image data yet
            if (product.getImageFileName() != null && product.getImageData() == null) {
                try {
                    String resourcePath = "static/images/" + product.getImageFileName();
                    ClassPathResource resource = new ClassPathResource(resourcePath);
                    
                    if (resource.exists()) {
                        try (InputStream inputStream = resource.getInputStream()) {
                            byte[] imageData = inputStream.readAllBytes();
                            product.setImageData(imageData);
                            product.setImageType("image/jpeg");
                            productRepository.save(product);
                            log.info("Loaded image bytes for product: {} ({} bytes)", product.getName(), imageData.length);
                        }
                    } else {
                        log.warn("Image file not found for product: {} at path: {}", product.getName(), resourcePath);
                    }
                } catch (IOException e) {
                    log.error("Error loading image for product: {}", product.getName(), e);
                }
            }
        }
        
        log.info("DataLoader completed");
    }
}
