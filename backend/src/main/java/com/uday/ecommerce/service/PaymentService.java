package com.uday.ecommerce.service;

import com.uday.ecommerce.dto.PaymentRequestDTO;
import com.uday.ecommerce.dto.PaymentResponseDTO;
import com.uday.ecommerce.dto.VerifyPaymentDTO;

public interface PaymentService {

    PaymentResponseDTO createPayment(PaymentRequestDTO request);

    String verifyPayment(VerifyPaymentDTO verifyPaymentDTO);
}