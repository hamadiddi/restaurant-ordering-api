package com.hamadiddi.restaurant.payment.controller;

import com.hamadiddi.restaurant.payment.service.PaymentService;

import com.hamadiddi.restaurant.order.dto.OrderResponse;
import com.hamadiddi.restaurant.payment.dto.CreatePaymentRequest;
import com.hamadiddi.restaurant.payment.dto.PaymentResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cashier/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @GetMapping("/served-orders")
    public List<OrderResponse> getServedOrders() {
        return paymentService.getServedOrders();
    }

    @GetMapping("/pending-orders")
    public List<OrderResponse> getPaymentPendingOrders() {
        return paymentService.getPaymentPendingOrders();
    }

    @PatchMapping("/orders/{orderId}/payment-pending")
    public OrderResponse markPaymentPending(@PathVariable Long orderId) {
        return paymentService.markPaymentPending(orderId);
    }

    @PostMapping("/orders/{orderId}/pay")
    public PaymentResponse markPaid(
            @PathVariable Long orderId,
            @Valid @RequestBody CreatePaymentRequest request) {
        return paymentService.markPaid(orderId, request);
    }
}
