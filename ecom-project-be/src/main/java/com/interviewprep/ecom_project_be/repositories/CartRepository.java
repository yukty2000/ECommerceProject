package com.interviewprep.ecom_project_be.repositories;

import com.interviewprep.ecom_project_be.models.CartItem;
import com.interviewprep.ecom_project_be.models.User;
import com.interviewprep.ecom_project_be.models.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartRepository extends JpaRepository<CartItem, Long> {
    List<CartItem> findByUser(User user);
    Optional<CartItem> findByUserAndProduct(User user, Product product);
    void deleteByUser(User user);
    void deleteByUserAndProduct(User user, Product product);
}
