package com.uday.ecommerce.repository;

import java.math.BigDecimal;
import java.util.List;
import com.uday.ecommerce.dto.ProductResponseDTO;
import java.util.List;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.uday.ecommerce.entity.Product;

@Repository
public interface ProductRepository  extends JpaRepository<Product, Long> {

// Search Product by name

List<Product> findByNameContainingIgnoreCase(String name);

List<Product> findByCategoryContainingIgnoreCase(String category);

List<Product> findByPriceBetween(
    BigDecimal minPrice ,
    BigDecimal maxPrice);

    

}
