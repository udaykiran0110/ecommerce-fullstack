package com.uday.ecommerce.dto;

import com.uday.ecommerce.entity.OrderStatus;

public class OrderStatusUpdateDTO {
    private OrderStatus status;

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }
    
}
