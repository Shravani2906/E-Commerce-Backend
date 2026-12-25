package com.shravani.ecommerce.repository;

import com.shravani.ecommerce.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    boolean existsByCategory_Id(Long categoryId);

    List<Product> findByNameContainingIgnoreCase(String name);
}
