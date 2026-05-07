package com.hamadiddi.restaurant.order.service;

import com.hamadiddi.restaurant.order.entity.CustomerOrder;
import com.hamadiddi.restaurant.order.entity.OrderItem;
import com.hamadiddi.restaurant.order.repository.CustomerOrderRepository;
import com.hamadiddi.restaurant.order.repository.OrderItemRepository;

import com.hamadiddi.restaurant.common.OrderStatus;
import com.hamadiddi.restaurant.common.TableStatus;
import com.hamadiddi.restaurant.exception.BadRequestException;
import com.hamadiddi.restaurant.exception.ResourceNotFoundException;
import com.hamadiddi.restaurant.menu.entity.MenuItem;
import com.hamadiddi.restaurant.menu.repository.MenuItemRepository;
import com.hamadiddi.restaurant.order.dto.CreateOrderRequest;
import com.hamadiddi.restaurant.order.dto.CustomerOrderTrackingResponse;
import com.hamadiddi.restaurant.order.dto.OrderItemResponse;
import com.hamadiddi.restaurant.order.dto.OrderResponse;
import com.hamadiddi.restaurant.table.entity.RestaurantTable;
import com.hamadiddi.restaurant.table.repository.RestaurantTableRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Year;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CustomerOrderService {

        private final CustomerOrderRepository customerOrderRepository;
        private final OrderItemRepository orderItemRepository;
        private final RestaurantTableRepository tableRepository;
        private final MenuItemRepository menuItemRepository;
        private final OrderStatusHistoryService historyService;

        @Transactional
        public OrderResponse createOrder(CreateOrderRequest request) {

                RestaurantTable table = resolveTable(request);
                table.setStatus(TableStatus.OCCUPIED);
                tableRepository.save(table);

                if (request.getItems() == null || request.getItems().isEmpty()) {
                        throw new BadRequestException("Order must have at least one item");
                }

                CustomerOrder order = CustomerOrder.builder()
                                .orderNumber(generateOrderNumber())
                                .table(table)
                                .status(OrderStatus.PENDING_WAITER_CONFIRMATION)
                                .customerNote(request.getCustomerNote())
                                .totalAmount(BigDecimal.ZERO)
                                .build();

                CustomerOrder savedOrder = customerOrderRepository.save(order);

                historyService.recordStatusChange(
                                savedOrder,
                                null,
                                OrderStatus.PENDING_WAITER_CONFIRMATION,
                                "CUSTOMER",
                                "Customer placed order from QR menu");

                List<OrderItem> orderItems = request.getItems().stream()
                                .map(itemRequest -> {
                                        MenuItem menuItem = menuItemRepository.findById(itemRequest.getMenuItemId())
                                                        .orElseThrow(() -> new ResourceNotFoundException(
                                                                        "Menu item not found"));

                                        if (Boolean.FALSE.equals(menuItem.getAvailable())) {
                                                throw new BadRequestException(menuItem.getName() + " is not available");
                                        }

                                        if (itemRequest.getQuantity() == null || itemRequest.getQuantity() <= 0) {
                                                throw new BadRequestException("Quantity must be greater than zero");
                                        }

                                        BigDecimal unitPrice = menuItem.getPrice();
                                        BigDecimal subtotal = unitPrice
                                                        .multiply(BigDecimal.valueOf(itemRequest.getQuantity()));

                                        return OrderItem.builder()
                                                        .order(savedOrder)
                                                        .menuItem(menuItem)
                                                        .quantity(itemRequest.getQuantity())
                                                        .unitPrice(unitPrice)
                                                        .subtotal(subtotal)
                                                        .note(itemRequest.getNote())
                                                        .build();
                                })
                                .toList();

                orderItemRepository.saveAll(orderItems);

                BigDecimal totalAmount = orderItems.stream()
                                .map(OrderItem::getSubtotal)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                savedOrder.setTotalAmount(totalAmount);
                CustomerOrder updatedOrder = customerOrderRepository.save(savedOrder);

                return mapToResponse(updatedOrder, orderItems);
        }

        private RestaurantTable resolveTable(CreateOrderRequest request) {
                String qrCode = clean(request.getQrCode());
                String tableNumber = clean(request.getTableNumber());

                if (qrCode != null) {
                        return tableRepository.findByQrCodeIgnoreCase(qrCode)
                                        .or(() -> tableRepository.findByTableNumberIgnoreCase(qrCode))
                                        .orElseThrow(() -> new ResourceNotFoundException("Invalid table or QR code"));
                }

                if (tableNumber != null) {
                        return tableRepository.findByTableNumberIgnoreCase(tableNumber)
                                        .orElseThrow(() -> new ResourceNotFoundException("Table not found"));
                }

                throw new BadRequestException("Table number or QR code is required");
        }

        private String clean(String value) {
                if (value == null || value.isBlank()) {
                        return null;
                }

                return value.trim();
        }

        public OrderResponse getOrderById(Long orderId) {
                CustomerOrder order = customerOrderRepository.findById(orderId)
                                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

                List<OrderItem> items = orderItemRepository.findByOrderId(orderId);

                return mapToResponse(order, items);
        }

        public CustomerOrderTrackingResponse trackOrder(Long orderId) {
                CustomerOrder order = customerOrderRepository.findById(orderId)
                                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

                return CustomerOrderTrackingResponse.builder()
                                .orderId(order.getId())
                                .orderNumber(order.getOrderNumber())
                                .tableNumber(order.getTable().getTableNumber())
                                .currentStatus(order.getStatus())
                                .totalAmount(order.getTotalAmount())
                                .timeline(historyService.getOrderHistory(orderId))
                                .build();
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

        private String generateOrderNumber() {
                return "ORD-" + Year.now().getValue() + "-" + UUID.randomUUID()
                                .toString()
                                .substring(0, 8)
                                .toUpperCase();
        }
}
