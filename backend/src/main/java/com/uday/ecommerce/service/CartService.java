package com.uday.ecommerce.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.uday.ecommerce.dto.CartItemResponseDTO;
import com.uday.ecommerce.dto.CartResponseDTO;
import com.uday.ecommerce.entity.Cart;
import com.uday.ecommerce.entity.CartItem;
import com.uday.ecommerce.entity.Product;
import com.uday.ecommerce.entity.User;

import com.uday.ecommerce.exception.ResourceNotFoundException;
import com.uday.ecommerce.repository.CartItemRepository;
import com.uday.ecommerce.repository.CartRepository;
import com.uday.ecommerce.repository.ProductRepository;
import com.uday.ecommerce.repository.UserRepository;


@Service
public class CartService {

private final CartRepository cartRepository;
private final CartItemRepository cartItemRepository;
private final ProductRepository productRepository;
private final UserRepository userRepository;

public CartService(
        CartRepository cartRepository,
        CartItemRepository cartItemRepository,
        ProductRepository productRepository,
        UserRepository userRepository) {

    this.cartRepository = cartRepository;
    this.cartItemRepository = cartItemRepository;
    this.productRepository = productRepository;
    this.userRepository = userRepository;
}

    // implementind addToCart method

    @Transactional
    public CartResponseDTO addToCart(String email,Long productId,Integer quantity){

        //finding the logged in user

        User user = userRepository.findByEmail(email)
        .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Product product = productRepository.findById(productId)
        .orElseThrow(()-> new ResourceNotFoundException("Product not found"));

        //validating the requsted   quantity

        System.out.println("Product ID: " + productId);
System.out.println("Quantity received: " + quantity);

        if(quantity == null || quantity<=0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");

        }

        if(product.getStockQuantity() < quantity) {
            throw new IllegalArgumentException("Insufficient Stock  Available");

        }

        //finding existing cart or create a new One

        Cart cart = cartRepository.findByUserId(user.getId())
        .orElseGet(()-> {
            Cart newCart = new Cart();
            newCart.setUser(user);
            return cartRepository.save(newCart);
        });

        Optional<CartItem> existingCartItem = cart.getItems()
        .stream()
        .filter(item -> item.getProduct().getId().equals(productId))
        .findFirst();

        if(existingCartItem.isPresent()) {

            // product already exists in the cart we increasing quanity 
            CartItem cartItem = existingCartItem.get();
            
            int newQuantity = cartItem.getQuantity() + quantity;
            if(newQuantity >  product.getStockQuantity()) {
                throw new IllegalArgumentException(

                "Requested Quantity exceeds available stock");
            }
            cartItem.setQuantity(newQuantity);
            cartItemRepository.save(cartItem);


        } else {

            CartItem newCartItem = new CartItem();

            newCartItem.setCart(cart);
            newCartItem.setProduct(product);
            newCartItem.setQuantity(quantity);

            cartItemRepository.save(newCartItem);
        }

        return convertToCartResponseDTO(cart);


    }

     private CartResponseDTO convertToCartResponseDTO(Cart cart) {

            List<CartItemResponseDTO> items = cart.getItems()
            .stream()
            .map(item-> {
                Product product = item.getProduct();
                BigDecimal subtotal = product.getPrice()
                .multiply(BigDecimal.valueOf(item.getQuantity()));

                return new CartItemResponseDTO(
                    product.getId(),
                    product.getName(),
                    product.getPrice(),
                    item.getQuantity(),
                    subtotal
                );
            }).toList();


            BigDecimal totalPrice = items.stream()
            .map(CartItemResponseDTO::getSubtotal)
            .reduce(BigDecimal.ZERO,BigDecimal::add);

            int totalItems = items.stream()
            .mapToInt(CartItemResponseDTO::getQuantity)
            .sum();

            return new CartResponseDTO(
                cart.getId(),
                items,
                totalItems,
                totalPrice
            );
        }


        //method to return CART I.E GETmYcart

        @Transactional(readOnly = true)

        public CartResponseDTO getMyCart(String email) {
            User user = userRepository.findByEmail(email)
            .orElseThrow(()-> new ResourceNotFoundException("User not found"));


            Cart cart = cartRepository.findByUserId(user.getId())
            .orElseThrow(()-> new ResourceNotFoundException("Cart not found"));

            return convertToCartResponseDTO(cart);
        }


        //method to updateCartItem

        @Transactional
        public CartResponseDTO updateCartItem(String email,
            Long productId,
            Integer quantity
        ) {

            //finding logged in User

            User user = userRepository.findByEmail(email)
            .orElseThrow(()-> new ResourceNotFoundException("User not found"));

            //finding user Cart

            Cart cart = cartRepository.findByUserId(user.getId())
            .orElseThrow(()-> new ResourceNotFoundException("Cart not found"));

            //cart items
            CartItem cartItem = cart.getItems()
            .stream()
            .filter(item-> item.getProduct().getId().equals(productId))
            .findFirst()
            .orElseThrow(()-> new ResourceNotFoundException("product ntot found in cart"));


            // checking available stock

            if (quantity == null || quantity <= 0) {
    throw new IllegalArgumentException(
        "Quantity must be greater than zero");
}

            if(cartItem.getProduct().getStockQuantity() < quantity ) {
                throw new IllegalArgumentException("Insufficient Stock available");

            }

            //updating quantity
            cartItem.setQuantity(quantity);

            return convertToCartResponseDTO(cart);
        }


        //deleting an item from a cart of a user

        @Transactional
        public CartResponseDTO removeCartItem(String email,Long productId) {

            User user = userRepository.findByEmail(email)
            .orElseThrow(()-> new ResourceNotFoundException("User not found "));

            Cart cart = cartRepository.findByUserId(user.getId())
            .orElseThrow(()-> new ResourceNotFoundException("Cart not found"));

            CartItem cartItem = cart.getItems()
                            .stream()
                            .filter(item-> item.getProduct().getId().equals(productId))
                            .findFirst()
                            .orElseThrow(()-> new ResourceNotFoundException("Product not found in cart"));

                       cart.getItems().remove(cartItem);
                       
                       return convertToCartResponseDTO(cart);
        }

        @Transactional
        public CartResponseDTO clearCart(String email) {
            
            User user  = userRepository.findByEmail(email)
            .orElseThrow(()-> new ResourceNotFoundException("User not found"));
        
        
            Cart cart = cartRepository.findByUserId(user.getId())
            .orElseThrow(()-> new ResourceNotFoundException("Cart not Found"));

            cart.getItems().clear();

            return convertToCartResponseDTO(cart);
        }

}
