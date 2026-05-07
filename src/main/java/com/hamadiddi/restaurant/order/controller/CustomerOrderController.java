package com.hamadiddi.restaurant.order.controller;

import com.hamadiddi.restaurant.order.service.CustomerOrderService;

import com.hamadiddi.restaurant.order.dto.CreateOrderRequest;
import com.hamadiddi.restaurant.order.dto.CustomerOrderTrackingResponse;
import com.hamadiddi.restaurant.order.dto.OrderResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customer/orders")
@RequiredArgsConstructor
public class CustomerOrderController {

    private final CustomerOrderService customerOrderService;

    @PostMapping
    public OrderResponse createOrder(@Valid @RequestBody CreateOrderRequest request) {
        return customerOrderService.createOrder(request);
    }

    @GetMapping("/{id}")
    public OrderResponse getOrderById(@PathVariable Long id) {
        return customerOrderService.getOrderById(id);
    }

    @GetMapping("/{id}/track")
    public CustomerOrderTrackingResponse trackOrder(@PathVariable Long id) {
        return customerOrderService.trackOrder(id);
    }
}
