package com.hamadiddi.restaurant.notification.controller;

import com.hamadiddi.restaurant.notification.service.OrderNotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequiredArgsConstructor
public class OrderNotificationController {

    private final OrderNotificationService notificationService;

    @GetMapping("/api/notifications/orders/stream")
    public SseEmitter streamStaffOrderUpdates() {
        return notificationService.subscribeToStaffOrderUpdates();
    }

    @GetMapping("/api/customer/orders/{orderId}/stream")
    public SseEmitter streamCustomerOrderUpdates(@PathVariable Long orderId) {
        return notificationService.subscribeToCustomerOrderUpdates(orderId);
    }
}
