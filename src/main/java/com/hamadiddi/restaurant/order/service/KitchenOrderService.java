package com.hamadiddi.restaurant.order.service;

import com.hamadiddi.restaurant.auth.service.CurrentUserService;
import com.hamadiddi.restaurant.order.entity.CustomerOrder;
import com.hamadiddi.restaurant.order.entity.OrderItem;
import com.hamadiddi.restaurant.order.repository.CustomerOrderRepository;
import com.hamadiddi.restaurant.order.repository.OrderItemRepository;

import com.hamadiddi.restaurant.common.OrderStatus;
import com.hamadiddi.restaurant.exception.BadRequestException;
import com.hamadiddi.restaurant.exception.ResourceNotFoundException;
import com.hamadiddi.restaurant.order.dto.OrderItemResponse;
import com.hamadiddi.restaurant.order.dto.OrderResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class KitchenOrderService {

    private final CustomerOrderRepository customerOrderRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderStatusHistoryService historyService;
    private final CurrentUserService currentUserService;

    public List<OrderResponse> getKitchenOrders() {
        return customerOrderRepository
                .findByStatusOrderByCreatedAtDesc(OrderStatus.SENT_TO_KITCHEN)
                .stream()
                .map(order -> mapToOrderResponse(order, orderItemRepository.findByOrderId(order.getId())))
                .toList();
    }

    public List<OrderResponse> getPreparingOrders() {
        return customerOrderRepository
                .findByStatusOrderByCreatedAtDesc(OrderStatus.PREPARING)
                .stream()
                .map(order -> mapToOrderResponse(order, orderItemRepository.findByOrderId(order.getId())))
                .toList();
    }

    public List<OrderResponse> getReadyOrders() {
        return customerOrderRepository
                .findByStatusOrderByCreatedAtDesc(OrderStatus.READY)
                .stream()
                .map(order -> mapToOrderResponse(order, orderItemRepository.findByOrderId(order.getId())))
                .toList();
    }

    @Transactional
    public OrderResponse startPreparing(Long orderId) {
        CustomerOrder order = customerOrderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        if (order.getStatus() != OrderStatus.SENT_TO_KITCHEN) {
            throw new BadRequestException("Only SENT_TO_KITCHEN orders can be prepared");
        }

        currentUserService.getCurrentUser().ifPresent(order::setChef);

        CustomerOrder saved = historyService.changeStatus(
                order,
                OrderStatus.PREPARING,
                currentUserService.getCurrentUsernameOrDefault("CHEF"),
                "Chef started preparing order");

        List<OrderItem> items = orderItemRepository.findByOrderId(orderId);

        return mapToOrderResponse(saved, items);
    }

    @Transactional
    public OrderResponse markReady(Long orderId) {
        CustomerOrder order = customerOrderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        if (order.getStatus() != OrderStatus.PREPARING) {
            throw new BadRequestException("Only PREPARING orders can be marked as ready");
        }

        CustomerOrder saved = historyService.changeStatus(
                order,
                OrderStatus.READY,
                currentUserService.getCurrentUsernameOrDefault("CHEF"),
                "Chef marked order as ready");

        List<OrderItem> items = orderItemRepository.findByOrderId(orderId);

        return mapToOrderResponse(saved, items);
    }

    private OrderResponse mapToOrderResponse(CustomerOrder order, List<OrderItem> items) {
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
