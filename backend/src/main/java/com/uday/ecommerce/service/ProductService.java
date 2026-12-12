
package com.uday.ecommerce.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.domain.Sort;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.uday.ecommerce.dto.ProductRequestDTO;
import com.uday.ecommerce.dto.ProductResponseDTO;
import com.uday.ecommerce.entity.Product;
import com.uday.ecommerce.exception.ResourceNotFoundException;
import com.uday.ecommerce.repository.ProductRepository;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    // Constructor Injection
    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // Convert Product Entity into ProductResponseDTO
    private ProductResponseDTO convertToDTO(Product product) {

        return new ProductResponseDTO(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStockQuantity(),
                product.getCategory()
        );
    }

    // 1. Get all products
    public List<ProductResponseDTO> getAllProducts() {

        return productRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // 2. Get product by ID
    public ProductResponseDTO getProductById(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product not found with ID: " + id));

        return convertToDTO(product);
    }

    // 3. Create product
    public ProductResponseDTO createProduct(ProductRequestDTO dto) {

        Product product = new Product();

        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setStockQuantity(dto.getStockQuantity());
        product.setCategory(dto.getCategory());

        Product savedProduct = productRepository.save(product);

        return convertToDTO(savedProduct);
    }

    // 4. Update product
    public ProductResponseDTO updateProduct(Long id, ProductRequestDTO dto) {

        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product not found with ID: " + id));

        existingProduct.setName(dto.getName());
        existingProduct.setDescription(dto.getDescription());
        existingProduct.setPrice(dto.getPrice());
        existingProduct.setStockQuantity(dto.getStockQuantity());
        existingProduct.setCategory(dto.getCategory());

        Product updatedProduct = productRepository.save(existingProduct);

        return convertToDTO(updatedProduct);
    }

    // 5. Delete product
    public void deleteProduct(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product not found with ID: " + id));

        productRepository.delete(product);
    }

    // 6. Search products by name
    public List<ProductResponseDTO> searchProductsByName(String name) {
        return productRepository.findByNameContainingIgnoreCase(name)
            .stream()
            .map(this::convertToDTO)
            .toList();
    }

    //7 Search products by category
    public List<ProductResponseDTO> searchProductsByCategory(String category){
        return productRepository.findByCategoryContainingIgnoreCase(category)
        .stream()
        .map(this::convertToDTO)
        .toList();
    }

    // 8 Filter Products by price range

    public List<ProductResponseDTO> getProductsByPriceRange(

        BigDecimal minPrice, BigDecimal maxPrice) {
        return productRepository.findByPriceBetween(minPrice, maxPrice)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    public Page<ProductResponseDTO> getAllProductsWithPagination(int page,int size) {

        Pageable pageable = PageRequest.of(page, size);

        return productRepository.findAll(pageable)
                .map(this::convertToDTO);
    }

    // products with sort 

    public Page<ProductResponseDTO> getSortedProducts(int page, int size, String sortBy,String direction){

        Sort sort = direction.equalsIgnoreCase("desc") ?
            Sort.by(sortBy).descending()
            :Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page,size,sort);

        return productRepository.findAll(pageable)
                .map(this::convertToDTO);
    }

    
}
