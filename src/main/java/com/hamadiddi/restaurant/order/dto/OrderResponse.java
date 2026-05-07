package com.hamadiddi.restaurant.order.dto;

import com.hamadiddi.restaurant.common.OrderStatus;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
public class OrderResponse {
    private Long id;
    private String orderNumber;
    private String tableNumber;
    private OrderStatus status;
    private String waiterUsername;
    private String cashierUsername;
    private String chefUsername;
    private BigDecimal totalAmount;
    private String customerNote;
    private LocalDateTime createdAt;
    private List<OrderItemResponse> items;
}
