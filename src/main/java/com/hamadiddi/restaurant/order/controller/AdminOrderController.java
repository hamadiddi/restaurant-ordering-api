package com.hamadiddi.restaurant.order.controller;

import com.hamadiddi.restaurant.order.dto.CancelOrderRequest;
import com.hamadiddi.restaurant.order.dto.OrderResponse;
import com.hamadiddi.restaurant.order.service.AdminOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/orders")
@RequiredArgsConstructor
public class AdminOrderController {

    private final AdminOrderService adminOrderService;

    @PatchMapping("/{orderId}/cancel")
    public OrderResponse cancelOrder(
            @PathVariable Long orderId,
            @RequestBody(required = false) CancelOrderRequest request) {
        return adminOrderService.cancelOrder(
                orderId,
                request != null ? request : new CancelOrderRequest());
    }
}
