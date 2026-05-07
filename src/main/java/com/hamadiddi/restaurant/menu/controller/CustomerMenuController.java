package com.hamadiddi.restaurant.menu.controller;

import com.hamadiddi.restaurant.menu.service.MenuService;

import com.hamadiddi.restaurant.menu.dto.MenuCategoryResponse;
import com.hamadiddi.restaurant.menu.dto.MenuItemResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customer/menu")
@RequiredArgsConstructor
public class CustomerMenuController {

    private final MenuService menuService;

    @GetMapping("/categories")
    public List<MenuCategoryResponse> getActiveCategories() {
        return menuService.getActiveCategories();
    }

    @GetMapping("/items")
    public List<MenuItemResponse> getAvailableMenuItems() {
        return menuService.getAvailableMenuItems();
    }

    @GetMapping("/categories/{categoryId}/items")
    public List<MenuItemResponse> getMenuItemsByCategory(@PathVariable Long categoryId) {
        return menuService.getMenuItemsByCategory(categoryId);
    }
}