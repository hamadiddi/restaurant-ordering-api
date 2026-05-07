package com.hamadiddi.restaurant.menu.service;

import com.hamadiddi.restaurant.menu.entity.MenuCategory;
import com.hamadiddi.restaurant.menu.repository.MenuCategoryRepository;
import com.hamadiddi.restaurant.menu.dto.MenuCategoryResponse;
import com.hamadiddi.restaurant.menu.entity.MenuItem;
import com.hamadiddi.restaurant.menu.repository.MenuItemRepository;
import com.hamadiddi.restaurant.menu.dto.MenuItemResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MenuService {

    private final MenuCategoryRepository categoryRepository;
    private final MenuItemRepository menuItemRepository;

    public List<MenuCategoryResponse> getActiveCategories() {
        return categoryRepository.findByActiveTrue()
                .stream()
                .map(this::mapCategoryToResponse)
                .toList();
    }

    public List<MenuItemResponse> getAvailableMenuItems() {
        return menuItemRepository.findByAvailableTrue()
                .stream()
                .map(this::mapItemToResponse)
                .toList();
    }

    public List<MenuItemResponse> getMenuItemsByCategory(Long categoryId) {
        return menuItemRepository.findByCategoryIdAndAvailableTrue(categoryId)
                .stream()
                .map(this::mapItemToResponse)
                .toList();
    }

    private MenuCategoryResponse mapCategoryToResponse(MenuCategory category) {
        return MenuCategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .active(category.getActive())
                .build();
    }

    private MenuItemResponse mapItemToResponse(MenuItem item) {
        return MenuItemResponse.builder()
                .id(item.getId())
                .name(item.getName())
                .description(item.getDescription())
                .price(item.getPrice())
                .imageUrl(item.getImageUrl())
                .available(item.getAvailable())
                .categoryId(item.getCategory().getId())
                .categoryName(item.getCategory().getName())
                .build();
    }
}
