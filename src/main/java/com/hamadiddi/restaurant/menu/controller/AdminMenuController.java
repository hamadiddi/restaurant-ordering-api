package com.hamadiddi.restaurant.menu.controller;

import com.hamadiddi.restaurant.menu.service.AdminMenuService;

import com.hamadiddi.restaurant.menu.dto.CreateCategoryRequest;
import com.hamadiddi.restaurant.menu.dto.CreateMenuItemRequest;
import com.hamadiddi.restaurant.menu.dto.MenuCategoryResponse;
import com.hamadiddi.restaurant.menu.dto.MenuItemResponse;
import com.hamadiddi.restaurant.menu.dto.UpdateCategoryRequest;
import com.hamadiddi.restaurant.menu.dto.UpdateMenuItemRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/menu")
@RequiredArgsConstructor
public class AdminMenuController {

    private final AdminMenuService adminMenuService;

    @PostMapping("/categories")
    public MenuCategoryResponse createCategory(@Valid @RequestBody CreateCategoryRequest request) {
        return adminMenuService.createCategory(request);
    }

    @GetMapping("/categories")
    public List<MenuCategoryResponse> getAllCategories() {
        return adminMenuService.getAllCategories();
    }

    @GetMapping("/categories/{id}")
    public MenuCategoryResponse getCategoryById(@PathVariable Long id) {
        return adminMenuService.getCategoryById(id);
    }

    @PutMapping("/categories/{id}")
    public MenuCategoryResponse updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCategoryRequest request) {
        return adminMenuService.updateCategory(id, request);
    }

    @PatchMapping("/categories/{id}/activate")
    public MenuCategoryResponse activateCategory(@PathVariable Long id) {
        return adminMenuService.activateCategory(id);
    }

    @PatchMapping("/categories/{id}/deactivate")
    public MenuCategoryResponse deactivateCategory(@PathVariable Long id) {
        return adminMenuService.deactivateCategory(id);
    }

    @DeleteMapping("/categories/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCategory(@PathVariable Long id) {
        adminMenuService.deleteCategory(id);
    }

    @PostMapping("/items")
    public MenuItemResponse createMenuItem(@Valid @RequestBody CreateMenuItemRequest request) {
        return adminMenuService.createMenuItem(request);
    }

    @GetMapping("/items")
    public List<MenuItemResponse> getAllMenuItems() {
        return adminMenuService.getAllMenuItems();
    }

    @GetMapping("/items/{id}")
    public MenuItemResponse getMenuItemById(@PathVariable Long id) {
        return adminMenuService.getMenuItemById(id);
    }

    @PutMapping("/items/{id}")
    public MenuItemResponse updateMenuItem(
            @PathVariable Long id,
            @Valid @RequestBody UpdateMenuItemRequest request) {
        return adminMenuService.updateMenuItem(id, request);
    }

    @PatchMapping("/items/{id}/activate")
    public MenuItemResponse activateMenuItem(@PathVariable Long id) {
        return adminMenuService.activateMenuItem(id);
    }

    @PatchMapping("/items/{id}/deactivate")
    public MenuItemResponse deactivateMenuItem(@PathVariable Long id) {
        return adminMenuService.deactivateMenuItem(id);
    }

    @DeleteMapping("/items/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMenuItem(@PathVariable Long id) {
        adminMenuService.deleteMenuItem(id);
    }
}
