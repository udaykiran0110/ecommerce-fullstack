package com.uday.ecommerce.service;

import com.uday.ecommerce.repository.OrderItemRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.*;

import org.hibernate.cache.spi.support.AbstractReadWriteAccess.Item;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.uday.ecommerce.repository.OrderRepository;
import com.uday.ecommerce.dto.OrderItemResponseDTO;
import com.uday.ecommerce.dto.OrderResponseDTO;
import com.uday.ecommerce.entity.Cart;
import com.uday.ecommerce.entity.CartItem;
import com.uday.ecommerce.entity.Order;
import com.uday.ecommerce.entity.OrderItem;
import com.uday.ecommerce.entity.OrderStatus;
import com.uday.ecommerce.entity.Product;
import com.uday.ecommerce.entity.User;
import com.uday.ecommerce.exception.ResourceNotFoundException;
import com.uday.ecommerce.repository.CartRepository;
import com.uday.ecommerce.repository.ProductRepository;
import com.uday.ecommerce.repository.UserRepository;

import jakarta.transaction.Transactional;

@Service
public class OrderService {

    private final OrderItemRepository orderItemRepository;
    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public OrderService(
            OrderRepository orderRepository,
            CartRepository cartRepository,
            ProductRepository productRepository,
            UserRepository userRepository, OrderItemRepository orderItemRepository) {

        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.orderItemRepository = orderItemRepository;
    }

    @Transactional
    public OrderResponseDTO placeOrder(String email) {

        // Find logged-in user
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("No user Found"));

        // Find user's cart
        Cart cart = cartRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Cart not Found"));

        // Validate empty cart
        if (cart.getItems().isEmpty()) {
            throw new IllegalArgumentException("Cart is Empty");
        }

        // Create new order
        Order order = new Order();
        order.setUser(user);
        order.setOrderNumber("ORD-" + UUID.randomUUID());
        order.setStatus(OrderStatus.PENDING);

        BigDecimal totalAmount = BigDecimal.ZERO;

        // Convert cart items into order items
        for (CartItem cartItem : cart.getItems()) {

            Product product = cartItem.getProduct();
            Integer quantity = cartItem.getQuantity();

            // Validate stock
            if (product.getStockQuantity() < quantity) {
                throw new IllegalArgumentException(
                        "Insufficient stock for " + product.getName());
            }

            BigDecimal subtotal = product.getPrice()
                    .multiply(BigDecimal.valueOf(quantity));

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setProductName(product.getName());
            orderItem.setPrice(product.getPrice());
            orderItem.setQuantity(quantity);
            orderItem.setSubtotal(subtotal);

            order.getItems().add(orderItem);

            totalAmount = totalAmount.add(subtotal);

            // Deduct stock
            product.setStockQuantity(product.getStockQuantity() - quantity);
        }

        // Set total amount after processing all items
        order.setTotalAmount(totalAmount);

        // Save order after processing all items
        Order savedOrder = orderRepository.save(order);

        // Clear cart
        cart.getItems().clear();

        // Build response
        List<OrderItemResponseDTO> itemDTOs = savedOrder.getItems()
                .stream()
                .map(item -> new OrderItemResponseDTO(
                        item.getProduct().getId(),
                        item.getProductName(),
                        item.getPrice(),
                        item.getQuantity(),
                        item.getSubtotal()))
                .toList();

        return new OrderResponseDTO(
                savedOrder.getId(),
                savedOrder.getOrderNumber(),
                itemDTOs,
                savedOrder.getTotalAmount(),
                savedOrder.getStatus(),
                savedOrder.getCreatedAt());
    }

    public Page<OrderResponseDTO> getMyOrders(
            String email, Pageable pageable) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not Found"));

        Page<Order> orders = orderRepository.findByUserId(user.getId(), pageable);

        return orders.map(order -> new OrderResponseDTO(
                order.getId(),
                order.getOrderNumber(),
                order.getItems().stream()
                        .map(item -> new OrderItemResponseDTO(
                                item.getProduct().getId(),
                                item.getProductName(),
                                item.getPrice(),
                                item.getQuantity(),
                                item.getSubtotal()))
                        .toList(),
                order.getTotalAmount(),
                order.getStatus(),
                order.getCreatedAt()));
    }

    // method to get Order By ID for a particular order

    public OrderResponseDTO getOrderById(String email, Long orderId) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Order order = orderRepository.findByIdAndUserId(orderId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not Found"));

        List<OrderItemResponseDTO> itemDTOs = order.getItems()
                .stream()
                .map(item -> new OrderItemResponseDTO(
                        item.getProduct().getId(),
                        item.getProductName(),
                        item.getPrice(),
                        item.getQuantity(),
                        item.getSubtotal()))
                .toList();

        return new OrderResponseDTO(
                order.getId(),
                order.getOrderNumber(),
                itemDTOs,
                order.getTotalAmount(),
                order.getStatus(),
                order.getCreatedAt());
    }

    @Transactional
    public OrderResponseDTO cancelOrder(String email, Long orderId) {

        // finding User

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User Not Found"));

        // finding the user belonged to the user

        Order order = orderRepository.findByIdAndUserId(orderId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not Found"));

        // checking whether order can be cancelled or not

        if (order.getStatus() != OrderStatus.PENDING &&
                order.getStatus() != OrderStatus.CONFIRMED) {
            throw new IllegalArgumentException("Order cannot be Cancelled");

        }

        // restoring product Stock

        for(OrderItem item: order.getItems()){
            Product product =  item.getProduct();

            product.setStockQuantity(
                product.getStockQuantity() + item.getQuantity()
            );
        }

        //updating Order Status

        order.setStatus(OrderStatus.CANCELLED);

        //Cconverting Order Items into DTOs

        List<OrderItemResponseDTO> itemDTOs = order.getItems()
        .stream()
        .map(item -> new OrderItemResponseDTO(
            item.getProduct().getId(),
            item.getProductName(),
            item.getPrice(),
            item.getQuantity(),
            item.getSubtotal()
        )).toList();

  // RETURNING ORDER Response

        return  new OrderResponseDTO(
            order.getId(),
            order.getOrderNumber(),
            itemDTOs,
            order.getTotalAmount(),
            order.getStatus(),
            order.getCreatedAt()
        );
    }

}