package com.hamadiddi.restaurant.notification.dto;

import com.hamadiddi.restaurant.common.OrderStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class OrderStatusEventResponse {
    private Long orderId;
    private String orderNumber;
    private String tableNumber;
    private OrderStatus oldStatus;
    private OrderStatus newStatus;
    private String changedBy;
    private String note;
    private LocalDateTime changedAt;
}
