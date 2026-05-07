package com.hamadiddi.restaurant.order.service;

import com.hamadiddi.restaurant.auth.service.CurrentUserService;
import com.hamadiddi.restaurant.order.entity.CustomerOrder;
import com.hamadiddi.restaurant.order.entity.OrderItem;
import com.hamadiddi.restaurant.order.repository.CustomerOrderRepository;
import com.hamadiddi.restaurant.order.repository.OrderItemRepository;

import com.hamadiddi.restaurant.common.OrderStatus;
import com.hamadiddi.restaurant.exception.BadRequestException;
import com.hamadiddi.restaurant.exception.ResourceNotFoundException;
import com.hamadiddi.restaurant.order.dto.ConfirmOrderRequest;
import com.hamadiddi.restaurant.order.dto.OrderItemResponse;
import com.hamadiddi.restaurant.order.dto.OrderResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WaiterOrderService {

    private final CustomerOrderRepository customerOrderRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderStatusHistoryService historyService;
    private final CurrentUserService currentUserService;

    public List<OrderResponse> getNewOrders() {
        return customerOrderRepository
                .findByStatusOrderByCreatedAtDesc(OrderStatus.PENDING_WAITER_CONFIRMATION)
                .stream()
                .map(order -> mapToResponse(order, orderItemRepository.findByOrderId(order.getId())))
                .toList();
    }

    public List<OrderResponse> getAllOrders() {
        return customerOrderRepository
                .findAllByOrderByCreatedAtDesc()
                .stream()
                .map(order -> mapToResponse(order, orderItemRepository.findByOrderId(order.getId())))
                .toList();
    }

    public OrderResponse getOrderDetails(Long orderId) {
        CustomerOrder order = customerOrderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        List<OrderItem> items = orderItemRepository.findByOrderId(orderId);

        return mapToResponse(order, items);
    }

    @Transactional
    public OrderResponse confirmOrder(Long orderId, ConfirmOrderRequest request) {
        CustomerOrder order = customerOrderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        if (order.getStatus() != OrderStatus.PENDING_WAITER_CONFIRMATION) {
            throw new BadRequestException("Only pending orders can be confirmed by waiter");
        }

        currentUserService.getCurrentUser().ifPresent(order::setWaiter);

        CustomerOrder saved = historyService.changeStatus(
                order,
                OrderStatus.CONFIRMED_BY_WAITER,
                currentUserService.getCurrentUsernameOrDefault(request.getWaiterName()),
                request.getNote());

        List<OrderItem> items = orderItemRepository.findByOrderId(orderId);

        return mapToResponse(saved, items);
    }

    @Transactional
    public OrderResponse markAsServed(Long orderId) {
        CustomerOrder order = customerOrderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        if (order.getStatus() != OrderStatus.READY) {
            throw new BadRequestException("Only READY orders can be marked as served");
        }

        CustomerOrder saved = historyService.changeStatus(
                order,
                OrderStatus.SERVED,
                currentUserService.getCurrentUsernameOrDefault("WAITER"),
                "Waiter served the order to customer");

        List<OrderItem> items = orderItemRepository.findByOrderId(orderId);

        return mapToResponse(saved, items);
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
