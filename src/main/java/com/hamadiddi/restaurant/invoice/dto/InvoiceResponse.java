package com.hamadiddi.restaurant.invoice.dto;

import com.hamadiddi.restaurant.common.InvoiceStatus;
import com.hamadiddi.restaurant.common.OrderStatus;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
public class InvoiceResponse {
    private Long id;
    private String invoiceNumber;
    private Long orderId;
    private String orderNumber;
    private String tableNumber;
    private BigDecimal totalAmount;
    private InvoiceStatus invoiceStatus;
    private OrderStatus orderStatus;
    private LocalDateTime generatedAt;
}