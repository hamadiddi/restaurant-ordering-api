package com.hamadiddi.restaurant.dashboard.dto;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class DashboardSummaryResponse {
    private long totalOrdersToday;
    private long pendingOrders;
    private long activeTables;
    private long paidOrdersToday;
    private BigDecimal todayRevenue;
}