
package com.uday.ecommerce.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.uday.ecommerce.dto.ProductRequestDTO;
import com.uday.ecommerce.dto.ProductResponseDTO;
import com.uday.ecommerce.service.ProductService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    // Constructor Injection
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // 1. Get all products
    @GetMapping
    public ResponseEntity<List<ProductResponseDTO>> getAllProducts() {

        List<ProductResponseDTO> products =
                productService.getAllProducts();

        return ResponseEntity.ok(products);
    }

    // Get all prodducts with pagination

    @GetMapping("/page")
    public ResponseEntity<Page<ProductResponseDTO>> getAllProductsWithPagination(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {

        Page<ProductResponseDTO> products=
                productService.getAllProductsWithPagination(page, size);

        return ResponseEntity.ok(products);
    }

    // 2. Get product by ID
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> getProductById(
            @PathVariable Long id) {

        ProductResponseDTO product =
                productService.getProductById(id);

        return ResponseEntity.ok(product);
    }

    // 3. Create a new product
    @PreAuthorize("hasRole('ADMIN')")
        @PostMapping
    public ResponseEntity<ProductResponseDTO> createProduct(
            @Valid @RequestBody ProductRequestDTO dto) {

        ProductResponseDTO savedProduct =
                productService.createProduct(dto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedProduct);
    }

    // 4. Update an existing product
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequestDTO dto) {

        ProductResponseDTO updatedProduct =
                productService.updateProduct(id, dto);

        return ResponseEntity.ok(updatedProduct);
    }

    // 5. Delete a product
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteProduct(
            @PathVariable Long id) {

        productService.deleteProduct(id);

        return ResponseEntity.ok(
                "Product deleted successfully!");
    }

    @GetMapping("/search")
    public ResponseEntity<List<ProductResponseDTO>> searchProducts(@RequestParam String name) {
        List<ProductResponseDTO> products = productService.searchProductsByName(name);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<ProductResponseDTO>> getProductByCategory(@PathVariable String category) {
        List<ProductResponseDTO> products = productService.searchProductsByCategory(category);
        return ResponseEntity.ok(products);
    }


    // Filter products by price range
    @GetMapping("/price")
    public ResponseEntity<List<ProductResponseDTO>> getProductsByPriceRange(
            @RequestParam BigDecimal minPrice,
            @RequestParam BigDecimal maxPrice) {

        List<ProductResponseDTO> products =
                productService.getProductsByPriceRange(minPrice, maxPrice);

        return ResponseEntity.ok(products);
    }

    //Pagination wit sorting

    @GetMapping("/sort")
    public ResponseEntity<Page<ProductResponseDTO>>getSortedProducts(

        @RequestParam(defaultValue  = "0") int page,
        @RequestParam(defaultValue = "5") int size,
        @RequestParam(defaultValue = "id") String sortBy,
        @RequestParam(defaultValue = "asc") String direction) {

            if(page<0) {
                throw new IllegalArgumentException("Page number cannot be negative");

            }

            if(size<=0 || size>100) {
                throw new IllegalArgumentException("Size must be between 1 and 100");
            }
        Page<ProductResponseDTO> products = productService.getSortedProducts(page, size, sortBy, direction);
        return ResponseEntity.ok(products);
    }

    

}
