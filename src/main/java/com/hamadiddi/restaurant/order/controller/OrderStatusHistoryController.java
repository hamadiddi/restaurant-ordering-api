package com.hamadiddi.restaurant.order.controller;

import com.hamadiddi.restaurant.order.service.OrderStatusHistoryService;

import com.hamadiddi.restaurant.order.dto.OrderStatusHistoryResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderStatusHistoryController {

    private final OrderStatusHistoryService historyService;

    @GetMapping("/{orderId}/history")
    public List<OrderStatusHistoryResponse> getOrderHistory(@PathVariable Long orderId) {
        return historyService.getOrderHistory(orderId);
    }
}