package com.hamadiddi.restaurant.order.controller;

import com.hamadiddi.restaurant.order.service.CashierOrderService;

import com.hamadiddi.restaurant.invoice.dto.InvoiceResponse;
import com.hamadiddi.restaurant.order.dto.OrderResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cashier/orders")
@RequiredArgsConstructor
public class CashierOrderController {

    private final CashierOrderService cashierOrderService;

    @GetMapping("/confirmed")
    public List<OrderResponse> getConfirmedOrders() {
        return cashierOrderService.getConfirmedOrders();
    }

    @GetMapping("/invoice-generated")
    public List<OrderResponse> getInvoiceGeneratedOrders() {
        return cashierOrderService.getInvoiceGeneratedOrders();
    }

    @PostMapping("/{orderId}/invoice")
    public InvoiceResponse generateInvoice(@PathVariable Long orderId) {
        return cashierOrderService.generateInvoice(orderId);
    }

    @PatchMapping("/{orderId}/send-to-kitchen")
    public OrderResponse sendToKitchen(@PathVariable Long orderId) {
        return cashierOrderService.sendToKitchen(orderId);
    }

    @GetMapping("/{orderId}/invoice")
    public InvoiceResponse getInvoiceByOrderId(@PathVariable Long orderId) {
        return cashierOrderService.getInvoiceByOrderId(orderId);
    }
}