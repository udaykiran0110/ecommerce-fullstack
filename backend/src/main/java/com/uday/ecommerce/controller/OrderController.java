package com.uday.ecommerce.controller;

import java.security.Principal;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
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
    
}
