package com.hamadiddi.restaurant.order.controller;

import com.hamadiddi.restaurant.order.service.WaiterOrderService;

import com.hamadiddi.restaurant.order.dto.ConfirmOrderRequest;
import com.hamadiddi.restaurant.order.dto.OrderResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/waiter/orders")
@RequiredArgsConstructor
public class WaiterOrderController {

    private final WaiterOrderService waiterOrderService;

    @GetMapping("/new")
    public List<OrderResponse> getNewOrders() {
        return waiterOrderService.getNewOrders();
    }

    @GetMapping
    public List<OrderResponse> getAllOrders() {
        return waiterOrderService.getAllOrders();
    }

    @GetMapping("/{orderId}")
    public OrderResponse getOrderDetails(@PathVariable Long orderId) {
        return waiterOrderService.getOrderDetails(orderId);
    }

    @PatchMapping("/{orderId}/confirm")
    public OrderResponse confirmOrder(
            @PathVariable Long orderId,
            @Valid @RequestBody ConfirmOrderRequest request) {
        return waiterOrderService.confirmOrder(orderId, request);
    }

    @PatchMapping("/{orderId}/served")
    public OrderResponse markAsServed(@PathVariable Long orderId) {
        return waiterOrderService.markAsServed(orderId);
    }
}
