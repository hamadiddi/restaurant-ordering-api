package com.hamadiddi.restaurant.payment.service;

import com.hamadiddi.restaurant.auth.service.CurrentUserService;
import com.hamadiddi.restaurant.payment.entity.Payment;
import com.hamadiddi.restaurant.payment.repository.PaymentRepository;

import com.hamadiddi.restaurant.common.InvoiceStatus;
import com.hamadiddi.restaurant.common.OrderStatus;
import com.hamadiddi.restaurant.common.TableStatus;
import com.hamadiddi.restaurant.exception.BadRequestException;
import com.hamadiddi.restaurant.exception.ResourceNotFoundException;
import com.hamadiddi.restaurant.invoice.entity.Invoice;
import com.hamadiddi.restaurant.invoice.repository.InvoiceRepository;
import com.hamadiddi.restaurant.order.entity.CustomerOrder;
import com.hamadiddi.restaurant.order.repository.CustomerOrderRepository;
import com.hamadiddi.restaurant.order.repository.OrderItemRepository;
import com.hamadiddi.restaurant.order.service.OrderStatusHistoryService;
import com.hamadiddi.restaurant.order.dto.OrderItemResponse;
import com.hamadiddi.restaurant.order.dto.OrderResponse;
import com.hamadiddi.restaurant.payment.dto.CreatePaymentRequest;
import com.hamadiddi.restaurant.payment.dto.PaymentResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final CustomerOrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final InvoiceRepository invoiceRepository;
    private final PaymentRepository paymentRepository;
    private final OrderStatusHistoryService historyService;
    private final CurrentUserService currentUserService;

    public List<OrderResponse> getServedOrders() {
        return orderRepository.findByStatusOrderByCreatedAtDesc(OrderStatus.SERVED)
                .stream()
                .map(order -> mapToOrderResponse(order))
                .toList();
    }

    public List<OrderResponse> getPaymentPendingOrders() {
        return orderRepository.findByStatusOrderByCreatedAtDesc(OrderStatus.PAYMENT_PENDING)
                .stream()
                .map(order -> mapToOrderResponse(order))
                .toList();
    }

    @Transactional
    public OrderResponse markPaymentPending(Long orderId) {
        CustomerOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        if (order.getStatus() != OrderStatus.SERVED) {
            throw new BadRequestException("Only SERVED orders can be marked as payment pending");
        }

        currentUserService.getCurrentUser().ifPresent(order::setCashier);

        CustomerOrder saved = historyService.changeStatus(
                order,
                OrderStatus.PAYMENT_PENDING,
                currentUserService.getCurrentUsernameOrDefault("CASHIER"),
                "Cashier marked order as payment pending");

        return mapToOrderResponse(saved);
    }

    @Transactional
    public PaymentResponse markPaid(Long orderId, CreatePaymentRequest request) {
        CustomerOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        if (order.getStatus() != OrderStatus.PAYMENT_PENDING) {
            throw new BadRequestException("Only PAYMENT_PENDING orders can be paid");
        }

        Invoice invoice = invoiceRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found for this order"));

        if (paymentRepository.existsByInvoice(invoice)) {
            throw new BadRequestException("Payment already exists for this invoice");
        }

        if (request.getPaymentMethod() == null) {
            throw new BadRequestException("Payment method is required");
        }

        if (request.getAmountPaid() == null ||
                request.getAmountPaid().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Amount paid must be greater than zero");
        }

        if (request.getAmountPaid().compareTo(invoice.getTotalAmount()) < 0) {
            throw new BadRequestException("Amount paid is less than invoice total");
        }

        currentUserService.getCurrentUser().ifPresent(order::setCashier);

        Payment payment = Payment.builder()
                .invoice(invoice)
                .amountPaid(request.getAmountPaid())
                .paymentMethod(request.getPaymentMethod())
                .build();

        Payment savedPayment = paymentRepository.save(payment);

        invoice.setStatus(InvoiceStatus.PAID);
        invoiceRepository.save(invoice);

        historyService.changeStatus(
                order,
                OrderStatus.PAID,
                currentUserService.getCurrentUsernameOrDefault("CASHIER"),
                "Payment completed");
        order.getTable().setStatus(TableStatus.AVAILABLE);

        return mapToPaymentResponse(savedPayment);
    }

    private OrderResponse mapToOrderResponse(CustomerOrder order) {
        var items = orderItemRepository.findByOrderId(order.getId());

        var itemResponses = items.stream()
                .map(item -> OrderItemResponse.builder()
                        .menuItemId(item.getMenuItem().getId())
                        .menuItemName(item.getMenuItem().getName())
                        .quantity(item.getQuantity())
                        .unitPrice(item.getUnitPrice())
                        .subtotal(item.getSubtotal())
                        .note(item.getNote())
                        .build())
                .toList();

        return OrderResponse.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .tableNumber(order.getTable().getTableNumber())
                .status(order.getStatus())
                .waiterUsername(order.getWaiter() != null ? order.getWaiter().getUsername() : null)
                .cashierUsername(order.getCashier() != null ? order.getCashier().getUsername() : null)
                .chefUsername(order.getChef() != null ? order.getChef().getUsername() : null)
                .totalAmount(order.getTotalAmount())
                .customerNote(order.getCustomerNote())
                .createdAt(order.getCreatedAt())
                .items(itemResponses)
                .build();
    }

    private PaymentResponse mapToPaymentResponse(Payment payment) {
        Invoice invoice = payment.getInvoice();
        CustomerOrder order = invoice.getOrder();

        return PaymentResponse.builder()
                .id(payment.getId())
                .invoiceNumber(invoice.getInvoiceNumber())
                .orderNumber(order.getOrderNumber())
                .tableNumber(order.getTable().getTableNumber())
                .totalAmount(invoice.getTotalAmount())
                .amountPaid(payment.getAmountPaid())
                .paymentMethod(payment.getPaymentMethod())
                .paidAt(payment.getPaidAt())
                .build();
    }
}
