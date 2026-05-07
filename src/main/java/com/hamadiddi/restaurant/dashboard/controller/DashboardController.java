package com.hamadiddi.restaurant.dashboard.controller;

import com.hamadiddi.restaurant.dashboard.dto.DashboardSummaryResponse;
import com.hamadiddi.restaurant.dashboard.service.DashboardService;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/summary")
    public DashboardSummaryResponse getSummary() {
        return dashboardService.getSummary();
    }
}