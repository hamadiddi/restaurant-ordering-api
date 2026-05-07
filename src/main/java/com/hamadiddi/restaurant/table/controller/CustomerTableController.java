package com.hamadiddi.restaurant.table.controller;

import com.hamadiddi.restaurant.table.service.RestaurantTableService;

import com.hamadiddi.restaurant.table.dto.RestaurantTableResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customer/tables")
@RequiredArgsConstructor
public class CustomerTableController {

    private final RestaurantTableService tableService;

    @GetMapping("/qr/{qrCode}")
    public RestaurantTableResponse getTableByQrCode(@PathVariable String qrCode) {
        return tableService.getTableByQrCode(qrCode);
    }

    @GetMapping("/number/{tableNumber}")
    public RestaurantTableResponse getTableByNumber(@PathVariable String tableNumber) {
        return tableService.getTableByNumber(tableNumber);
    }
}
