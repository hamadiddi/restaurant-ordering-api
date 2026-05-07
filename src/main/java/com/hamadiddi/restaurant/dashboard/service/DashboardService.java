package com.hamadiddi.restaurant.dashboard.service;

import com.hamadiddi.restaurant.common.OrderStatus;
import com.hamadiddi.restaurant.common.TableStatus;
import com.hamadiddi.restaurant.dashboard.dto.DashboardSummaryResponse;
import com.hamadiddi.restaurant.order.repository.CustomerOrderRepository;
import com.hamadiddi.restaurant.payment.repository.PaymentRepository;
import com.hamadiddi.restaurant.table.repository.RestaurantTableRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final CustomerOrderRepository orderRepository;
    private final RestaurantTableRepository tableRepository;
    private final PaymentRepository paymentRepository;

    public DashboardSummaryResponse getSummary() {
        LocalDateTime start = LocalDate.now().atStartOfDay();
        LocalDateTime end = LocalDate.now().plusDays(1).atStartOfDay();

        long totalOrdersToday = orderRepository.countByCreatedAtBetween(start, end);

        long pendingOrders = orderRepository.countByStatus(
                OrderStatus.PENDING_WAITER_CONFIRMATION);

        long activeTables = tableRepository.countByStatus(
                TableStatus.OCCUPIED);

        long paidOrdersToday = orderRepository.countByStatusAndCreatedAtBetween(
                OrderStatus.PAID,
                start,
                end);

        BigDecimal todayRevenue = paymentRepository.getTodayRevenue(start, end);

        return DashboardSummaryResponse.builder()
                .totalOrdersToday(totalOrdersToday)
                .pendingOrders(pendingOrders)
                .activeTables(activeTables)
                .paidOrdersToday(paidOrdersToday)
                .todayRevenue(todayRevenue)
                .build();
    }
}