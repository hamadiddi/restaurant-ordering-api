package com.hamadiddi.restaurant.order.service;

import com.hamadiddi.restaurant.order.entity.CustomerOrder;
import com.hamadiddi.restaurant.order.entity.OrderStatusHistory;
import com.hamadiddi.restaurant.order.repository.CustomerOrderRepository;
import com.hamadiddi.restaurant.order.repository.OrderStatusHistoryRepository;

import com.hamadiddi.restaurant.common.OrderStatus;
import com.hamadiddi.restaurant.notification.dto.OrderStatusEventResponse;
import com.hamadiddi.restaurant.notification.service.OrderNotificationService;
import com.hamadiddi.restaurant.order.dto.OrderStatusHistoryResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderStatusHistoryService {

        private final OrderStatusHistoryRepository historyRepository;
        private final CustomerOrderRepository customerOrderRepository;
        private final OrderNotificationService notificationService;

        public CustomerOrder changeStatus(
                        CustomerOrder order,
                        OrderStatus newStatus,
                        String changedBy,
                        String note) {
                OrderStatus oldStatus = order.getStatus();

                order.setStatus(newStatus);
                CustomerOrder savedOrder = customerOrderRepository.save(order);

                recordStatusChange(
                                savedOrder,
                                oldStatus,
                                newStatus,
                                changedBy,
                                note);

                return savedOrder;
        }

        public void recordStatusChange(
                        CustomerOrder order,
                        OrderStatus oldStatus,
                        OrderStatus newStatus,
                        String changedBy,
                        String note) {
                OrderStatusHistory history = OrderStatusHistory.builder()
                                .order(order)
                                .oldStatus(oldStatus)
                                .newStatus(newStatus)
                                .changedBy(changedBy)
                                .note(note)
                                .build();

                OrderStatusHistory saved = historyRepository.save(history);

                notificationService.publishOrderStatusChanged(OrderStatusEventResponse.builder()
                                .orderId(order.getId())
                                .orderNumber(order.getOrderNumber())
                                .tableNumber(order.getTable().getTableNumber())
                                .oldStatus(oldStatus)
                                .newStatus(newStatus)
                                .changedBy(changedBy)
                                .note(note)
                                .changedAt(saved.getChangedAt() != null ? saved.getChangedAt() : LocalDateTime.now())
                                .build());
        }

        public List<OrderStatusHistoryResponse> getOrderHistory(Long orderId) {
                return historyRepository.findByOrderIdOrderByChangedAtAsc(orderId)
                                .stream()
                                .map(history -> OrderStatusHistoryResponse.builder()
                                                .oldStatus(history.getOldStatus())
                                                .newStatus(history.getNewStatus())
                                                .changedBy(history.getChangedBy())
                                                .note(history.getNote())
                                                .changedAt(history.getChangedAt())
                                                .build())
                                .toList();
        }
}
