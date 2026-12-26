package com.uday.ecommerce.controller;

import java.security.Principal;

import org.springframework.data.domain.Pageable;
import org.apache.catalina.connector.Response;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.uday.ecommerce.dto.OrderResponseDTO;
import com.uday.ecommerce.entity.Order;
import com.uday.ecommerce.service.OrderService;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;

    }

    @PostMapping
    public ResponseEntity<OrderResponseDTO> placeOrder(Principal principal) {
        OrderResponseDTO response = orderService.placeOrder(principal.getName());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<Page<OrderResponseDTO>> getMyOrders(
            Principal principal,
            Pageable pageable) {
        Page<OrderResponseDTO> orders = orderService.getMyOrders(principal.getName(), pageable);
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponseDTO> getOrderById(
            @PathVariable Long orderId, Principal principal) {
        OrderResponseDTO response = orderService.getOrderById(principal.getName(), orderId);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{orderId}/cancel")

    public ResponseEntity<OrderResponseDTO> cancelOrder(
        @PathVariable Long orderId,Principal principal
    ) {
        return ResponseEntity.ok(
            orderService.cancelOrder(principal.getName(), orderId)
        );
    }

}
