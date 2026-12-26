package com.uday.ecommerce.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.uday.ecommerce.entity.PaymentStatus;

public class PaymentResponseDTO {

    private Long paymentId;
    private Long orderId;
    private BigDecimal amount;
    private PaymentStatus status;
    private String paymentMethod;
    private String gateWayOrderId;
    private LocalDateTime createdAt;

    public PaymentResponseDTO() {

    }

    public PaymentResponseDTO(
        Long paymentId,
        Long OrderId,
        BigDecimal amount,
        PaymentStatus status,
        String paymentMethod,
        String gateWayOrderId,
        LocalDateTime createdAt
    ) {
        this.paymentId = paymentId;
        this.orderId = orderId;
        this.amount= amount;
        this.status = status;
        this.paymentMethod = paymentMethod;
        this.gateWayOrderId = gateWayOrderId;
        this.createdAt = createdAt;
    }

    public Long getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(Long paymentId) {
        this.paymentId = paymentId;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public void setStatus(PaymentStatus status) {
        this.status = status;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getGateWayOrderId() {
        return gateWayOrderId;
    }

    public void setGateWayOrderId(String gateWayOrderId) {
        this.gateWayOrderId = gateWayOrderId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }


    
}
