package com.hamadiddi.restaurant.menu.service;

import com.hamadiddi.restaurant.exception.BadRequestException;
import com.hamadiddi.restaurant.exception.ResourceNotFoundException;
import com.hamadiddi.restaurant.menu.dto.CreateCategoryRequest;
import com.hamadiddi.restaurant.menu.dto.CreateMenuItemRequest;
import com.hamadiddi.restaurant.menu.dto.MenuCategoryResponse;
import com.hamadiddi.restaurant.menu.dto.MenuItemResponse;
import com.hamadiddi.restaurant.menu.dto.UpdateCategoryRequest;
import com.hamadiddi.restaurant.menu.dto.UpdateMenuItemRequest;
import com.hamadiddi.restaurant.menu.entity.MenuCategory;
import com.hamadiddi.restaurant.menu.entity.MenuItem;
import com.hamadiddi.restaurant.menu.repository.MenuCategoryRepository;
import com.hamadiddi.restaurant.menu.repository.MenuItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminMenuService {

    private final MenuCategoryRepository categoryRepository;
    private final MenuItemRepository menuItemRepository;

    public MenuCategoryResponse createCategory(CreateCategoryRequest request) {
        String name = request.getName().trim();

        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new BadRequestException("Category name already exists");
        }

        MenuCategory category = MenuCategory.builder()
                .name(name)
                .description(request.getDescription())
                .active(true)
                .build();

        MenuCategory saved = categoryRepository.save(category);

        return mapCategoryToResponse(saved);
    }

    public List<MenuCategoryResponse> getAllCategories() {
        return categoryRepository.findAll()
                .stream()
                .map(this::mapCategoryToResponse)
                .toList();
    }

    public MenuCategoryResponse getCategoryById(Long id) {
        return mapCategoryToResponse(findCategoryById(id));
    }

    public MenuCategoryResponse updateCategory(Long id, UpdateCategoryRequest request) {
        MenuCategory category = findCategoryById(id);
        String name = request.getName().trim();

        if (categoryRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new BadRequestException("Category name already exists");
        }

        category.setName(name);
        category.setDescription(request.getDescription());

        return mapCategoryToResponse(categoryRepository.save(category));
    }

    public MenuCategoryResponse activateCategory(Long id) {
        MenuCategory category = findCategoryById(id);
        category.setActive(true);
        return mapCategoryToResponse(categoryRepository.save(category));
    }

    public MenuCategoryResponse deactivateCategory(Long id) {
        MenuCategory category = findCategoryById(id);
        category.setActive(false);
        return mapCategoryToResponse(categoryRepository.save(category));
    }

    public void deleteCategory(Long id) {
        MenuCategory category = findCategoryById(id);
        categoryRepository.delete(category);
    }

    public MenuItemResponse createMenuItem(CreateMenuItemRequest request) {
        MenuCategory category = findCategoryById(request.getCategoryId());

        MenuItem item = MenuItem.builder()
                .category(category)
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .imageUrl(request.getImageUrl())
                .available(true)
                .build();

        MenuItem saved = menuItemRepository.save(item);

        return mapItemToResponse(saved);
    }

    public List<MenuItemResponse> getAllMenuItems() {
        return menuItemRepository.findAll()
                .stream()
                .map(this::mapItemToResponse)
                .toList();
    }

    public MenuItemResponse getMenuItemById(Long id) {
        return mapItemToResponse(findMenuItemById(id));
    }

    public MenuItemResponse updateMenuItem(Long id, UpdateMenuItemRequest request) {
        MenuItem item = findMenuItemById(id);
        MenuCategory category = findCategoryById(request.getCategoryId());

        item.setCategory(category);
        item.setName(request.getName().trim());
        item.setDescription(request.getDescription());
        item.setPrice(request.getPrice());
        item.setImageUrl(request.getImageUrl());

        return mapItemToResponse(menuItemRepository.save(item));
    }

    public MenuItemResponse activateMenuItem(Long id) {
        MenuItem item = findMenuItemById(id);
        item.setAvailable(true);
        return mapItemToResponse(menuItemRepository.save(item));
    }

    public MenuItemResponse deactivateMenuItem(Long id) {
        MenuItem item = findMenuItemById(id);
        item.setAvailable(false);
        return mapItemToResponse(menuItemRepository.save(item));
    }

    public void deleteMenuItem(Long id) {
        MenuItem item = findMenuItemById(id);
        menuItemRepository.delete(item);
    }

    private MenuCategory findCategoryById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
    }

    private MenuItem findMenuItemById(Long id) {
        return menuItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found"));
    }

    private MenuCategoryResponse mapCategoryToResponse(MenuCategory category) {
        return MenuCategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .active(category.getActive())
                .build();
    }

    private MenuItemResponse mapItemToResponse(MenuItem saved) {
        return MenuItemResponse.builder()
                .id(saved.getId())
                .name(saved.getName())
                .description(saved.getDescription())
                .price(saved.getPrice())
                .imageUrl(saved.getImageUrl())
                .available(saved.getAvailable())
                .categoryId(saved.getCategory().getId())
                .categoryName(saved.getCategory().getName())
                .build();
    }
}
