package com.hamadiddi.restaurant.payment.dto;

import com.hamadiddi.restaurant.common.PaymentMethod;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
public class PaymentResponse {
    private Long id;
    private String invoiceNumber;
    private String orderNumber;
    private String tableNumber;
    private BigDecimal totalAmount;
    private BigDecimal amountPaid;
    private PaymentMethod paymentMethod;
    private LocalDateTime paidAt;
}