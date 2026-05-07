package com.hamadiddi.restaurant.order.dto;

import com.hamadiddi.restaurant.common.OrderStatus;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Builder
public class CustomerOrderTrackingResponse {
    private Long orderId;
    private String orderNumber;
    private String tableNumber;
    private OrderStatus currentStatus;
    private BigDecimal totalAmount;
    private List<OrderStatusHistoryResponse> timeline;
}