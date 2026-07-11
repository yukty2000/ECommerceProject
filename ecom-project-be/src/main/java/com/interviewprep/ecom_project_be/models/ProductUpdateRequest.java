package com.interviewprep.ecom_project_be.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductUpdateRequest {
    private String name;
    private BigDecimal price;
    private String description;
    private String brand;
    private String category;
    private int quantity;
    private MultipartFile imageFile;  // Optional - leave null to keep current image
}
