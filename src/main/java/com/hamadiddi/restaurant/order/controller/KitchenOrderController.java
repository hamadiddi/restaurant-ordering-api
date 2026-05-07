package com.hamadiddi.restaurant.order.controller;

import com.hamadiddi.restaurant.order.service.KitchenOrderService;

import com.hamadiddi.restaurant.order.dto.OrderResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/kitchen/orders")
@RequiredArgsConstructor
public class KitchenOrderController {

    private final KitchenOrderService kitchenOrderService;

    @GetMapping("/new")
    public List<OrderResponse> getKitchenOrders() {
        return kitchenOrderService.getKitchenOrders();
    }

    @GetMapping("/preparing")
    public List<OrderResponse> getPreparingOrders() {
        return kitchenOrderService.getPreparingOrders();
    }

    @GetMapping("/ready")
    public List<OrderResponse> getReadyOrders() {
        return kitchenOrderService.getReadyOrders();
    }

    @PatchMapping("/{orderId}/start-preparing")
    public OrderResponse startPreparing(@PathVariable Long orderId) {
        return kitchenOrderService.startPreparing(orderId);
    }

    @PatchMapping("/{orderId}/ready")
    public OrderResponse markReady(@PathVariable Long orderId) {
        return kitchenOrderService.markReady(orderId);
    }
}