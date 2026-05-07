package com.hamadiddi.restaurant.config;

import com.hamadiddi.restaurant.auth.entity.Role;
import com.hamadiddi.restaurant.auth.entity.User;
import com.hamadiddi.restaurant.auth.repository.UserRepository;
import com.hamadiddi.restaurant.common.TableStatus;
import com.hamadiddi.restaurant.menu.entity.MenuCategory;
import com.hamadiddi.restaurant.menu.entity.MenuItem;
import com.hamadiddi.restaurant.menu.repository.MenuCategoryRepository;
import com.hamadiddi.restaurant.menu.repository.MenuItemRepository;
import com.hamadiddi.restaurant.table.entity.RestaurantTable;
import com.hamadiddi.restaurant.table.repository.RestaurantTableRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RestaurantTableRepository tableRepository;
    private final MenuCategoryRepository categoryRepository;
    private final MenuItemRepository menuItemRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedUsers();
        seedTables();
        seedMenu();
    }

    private void seedUsers() {
        createUserIfMissing("admin", "password123", Role.ADMIN);
        createUserIfMissing("waiter", "password123", Role.WAITER);
        createUserIfMissing("cashier", "password123", Role.CASHIER);
        createUserIfMissing("chef", "password123", Role.CHEF);
    }

    private void createUserIfMissing(String username, String password, Role role) {
        if (userRepository.existsByUsername(username)) {
            return;
        }

        userRepository.save(User.builder()
                .username(username)
                .password(passwordEncoder.encode(password))
                .role(role)
                .enabled(true)
                .build());
    }

    private void seedTables() {
        createTableIfMissing("T1", "QR-T1");
        createTableIfMissing("T2", "QR-T2");
        createTableIfMissing("T3", "QR-T3");
        createTableIfMissing("T4", "QR-T4");
        createTableIfMissing("T5", "QR-T5");
    }

    private void createTableIfMissing(String tableNumber, String qrCode) {
        if (tableRepository.existsByTableNumberIgnoreCase(tableNumber)) {
            return;
        }

        tableRepository.save(RestaurantTable.builder()
                .tableNumber(tableNumber)
                .qrCode(qrCode)
                .status(TableStatus.AVAILABLE)
                .build());
    }

    private void seedMenu() {
        MenuCategory mainFood = createCategoryIfMissing("Main Food", "Vyakula vikuu");
        MenuCategory drinks = createCategoryIfMissing("Drinks", "Vinywaji");
        MenuCategory snacks = createCategoryIfMissing("Snacks", "Vitafunwa");

        createMenuItemIfMissing(mainFood, "Pilau Kuku", "Pilau na kuku", "8000");
        createMenuItemIfMissing(mainFood, "Chips Mayai", "Chips na mayai", "5000");
        createMenuItemIfMissing(mainFood, "Chicken Biryani", "Biryani ya kuku", "10000");
        createMenuItemIfMissing(drinks, "Mango Juice", "Juisi ya embe", "3000");
        createMenuItemIfMissing(drinks, "Water", "Maji ya kunywa", "1000");
        createMenuItemIfMissing(snacks, "Samosa", "Samosa ya nyama", "1500");
    }

    private MenuCategory createCategoryIfMissing(String name, String description) {
        return categoryRepository.findAll()
                .stream()
                .filter(category -> category.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElseGet(() -> categoryRepository.save(MenuCategory.builder()
                        .name(name)
                        .description(description)
                        .active(true)
                        .build()));
    }

    private void createMenuItemIfMissing(
            MenuCategory category,
            String name,
            String description,
            String price) {
        if (menuItemRepository.existsByNameIgnoreCase(name)) {
            return;
        }

        menuItemRepository.save(MenuItem.builder()
                .category(category)
                .name(name)
                .description(description)
                .price(new BigDecimal(price))
                .available(true)
                .build());
    }
}
