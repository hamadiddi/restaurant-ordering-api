package com.hamadiddi.restaurant.table.controller;

import com.hamadiddi.restaurant.table.service.RestaurantTableService;

import com.hamadiddi.restaurant.common.TableStatus;
import com.hamadiddi.restaurant.table.dto.CreateTableRequest;
import com.hamadiddi.restaurant.table.dto.RestaurantTableResponse;
import com.hamadiddi.restaurant.table.dto.UpdateTableRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/tables")
@RequiredArgsConstructor
public class RestaurantTableController {

    private final RestaurantTableService tableService;

    @PostMapping
    public RestaurantTableResponse createTable(@Valid @RequestBody CreateTableRequest request) {
        return tableService.createTable(request);
    }

    @GetMapping
    public List<RestaurantTableResponse> getAllTables() {
        return tableService.getAllTables();
    }

    @GetMapping("/{id}")
    public RestaurantTableResponse getTableById(@PathVariable Long id) {
        return tableService.getTableById(id);
    }

    @PutMapping("/{id}")
    public RestaurantTableResponse updateTable(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTableRequest request) {
        return tableService.updateTable(id, request);
    }

    @PatchMapping("/{id}/status")
    public RestaurantTableResponse changeTableStatus(
            @PathVariable Long id,
            @RequestParam TableStatus status) {
        return tableService.changeTableStatus(id, status);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTable(@PathVariable Long id) {
        tableService.deleteTable(id);
    }
}
