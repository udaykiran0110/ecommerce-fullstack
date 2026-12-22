package com.uday.ecommerce.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class CartItemRequestDTO {

  
    @NotNull(message="Quantity is required")
    @Positive(message="Quantity must be greater than zero")
    private Integer quantity;

        private Long productId;

    public CartItemRequestDTO() {

    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    
}
