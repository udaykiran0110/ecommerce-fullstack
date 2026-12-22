package com.uday.ecommerce.controller;

import com.uday.ecommerce.dto.CartItemRequestDTO;
import com.uday.ecommerce.dto.CartItemUpdateRequestDTO;
import com.uday.ecommerce.dto.CartResponseDTO;
import com.uday.ecommerce.repository.CartRepository;

import java.security.Principal;



import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.uday.ecommerce.service.CartService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;
    
    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @PostMapping("/items")
    public ResponseEntity<CartResponseDTO> addToCart (
        @RequestBody CartItemRequestDTO request,
        Principal principal
    ) {
        CartResponseDTO response = cartService.addToCart(

            principal.getName(),
            request.getProductId(),
            request.getQuantity()
            
            );

            return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<CartResponseDTO> getMyCart(Principal principal) {
        CartResponseDTO response = 
        cartService.getMyCart(principal.getName());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/item/{productId}")
    public ResponseEntity<CartResponseDTO> updateCartItem(
        @PathVariable Long productId,
        @Valid @RequestBody CartItemUpdateRequestDTO request,
        Principal principal
    ) {
        CartResponseDTO response= cartService.updateCartItem(
            principal.getName(), productId, request.getQuantity());

            return ResponseEntity.ok(response);
    }

    //deleting a product from cart

    @DeleteMapping("/items/{productId}")

    public ResponseEntity<CartResponseDTO> removeCartItem(
        @PathVariable Long productId,
        Principal principal
    ) {
        CartResponseDTO response =cartService.removeCartItem(
            principal.getName(), productId);

            return ResponseEntity.ok(response);

    }


    @DeleteMapping
    public ResponseEntity<CartResponseDTO> clearCart(Principal principal) {
        CartResponseDTO response = cartService.clearCart(principal.getName());

        return ResponseEntity.ok(response);
    }
}
