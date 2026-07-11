package com.interviewprep.ecom_project_be.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartItemResponse {
    private Long cartItemId;
    private Long productId;
    private String productName;
    private String category;
    private BigDecimal price;
    private int quantity;
    private BigDecimal subtotal;
    private boolean available;
}
