package com.interviewprep.ecom_project_be.repositories;

import com.interviewprep.ecom_project_be.models.Product;
import com.interviewprep.ecom_project_be.models.ProductResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    
    @Query("SELECT new com.interviewprep.ecom_project_be.models.ProductResponse(p.id, p.name, p.price, p.description, p.brand, p.category, p.available, p.quantity, p.releaseDate) FROM Product p")
    List<ProductResponse> findAllProductsWithoutImages();
    
    @Query("SELECT new com.interviewprep.ecom_project_be.models.ProductResponse(p.id, p.name, p.price, p.description, p.brand, p.category, p.available, p.quantity, p.releaseDate) FROM Product p WHERE p.id = :id")
    Optional<ProductResponse> findProductByIdWithoutImages(@Param("id") Long id);
    
    @Query(value = "SELECT p.id, p.name FROM product p " +
           "WHERE p.id IN (SELECT \"KEY\" FROM SEARCH('IDX_PRODUCT_FT', :searchQuery, 0)) " +
           "ORDER BY p.name ASC", nativeQuery = true)
    List<Map<String, Object>> searchProductsFulltext(@Param("searchQuery") String searchQuery);
    
    @Query(value = "SELECT p.id, p.name FROM product p " +
           "WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "OR LOWER(p.description) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "OR LOWER(p.brand) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "OR LOWER(p.category) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "ORDER BY p.name ASC", nativeQuery = true)
    List<Map<String, Object>> searchProductsFallback(@Param("query") String query);
}
