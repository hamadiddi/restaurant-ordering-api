package com.hamadiddi.restaurant.order.service;

import com.hamadiddi.restaurant.auth.service.CurrentUserService;
import com.hamadiddi.restaurant.common.InvoiceStatus;
import com.hamadiddi.restaurant.common.OrderStatus;
import com.hamadiddi.restaurant.common.TableStatus;
import com.hamadiddi.restaurant.exception.BadRequestException;
import com.hamadiddi.restaurant.exception.ResourceNotFoundException;
import com.hamadiddi.restaurant.invoice.repository.InvoiceRepository;
import com.hamadiddi.restaurant.order.dto.CancelOrderRequest;
import com.hamadiddi.restaurant.order.dto.OrderItemResponse;
import com.hamadiddi.restaurant.order.dto.OrderResponse;
import com.hamadiddi.restaurant.order.entity.CustomerOrder;
import com.hamadiddi.restaurant.order.entity.OrderItem;
import com.hamadiddi.restaurant.order.repository.CustomerOrderRepository;
import com.hamadiddi.restaurant.order.repository.OrderItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminOrderService {

    private final CustomerOrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final InvoiceRepository invoiceRepository;
    private final OrderStatusHistoryService historyService;
    private final CurrentUserService currentUserService;

    @Transactional
    public OrderResponse cancelOrder(Long orderId, CancelOrderRequest request) {
        CustomerOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        if (order.getStatus() == OrderStatus.PAID || order.getStatus() == OrderStatus.CANCELLED) {
            throw new BadRequestException("Only unpaid active orders can be cancelled");
        }

        invoiceRepository.findByOrderId(orderId)
                .ifPresent(invoice -> {
                    invoice.setStatus(InvoiceStatus.CANCELLED);
                    invoiceRepository.save(invoice);
                });

        CustomerOrder saved = historyService.changeStatus(
                order,
                OrderStatus.CANCELLED,
                currentUserService.getCurrentUsernameOrDefault("ADMIN"),
                request.getNote() != null ? request.getNote() : "Order cancelled");
        saved.getTable().setStatus(TableStatus.AVAILABLE);

        return mapToResponse(saved, orderItemRepository.findByOrderId(orderId));
    }

    private OrderResponse mapToResponse(CustomerOrder order, List<OrderItem> items) {
        List<OrderItemResponse> itemResponses = items.stream()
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
}
