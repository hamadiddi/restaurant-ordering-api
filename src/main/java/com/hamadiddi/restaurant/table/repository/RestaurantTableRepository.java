package com.hamadiddi.restaurant.table.repository;

import com.hamadiddi.restaurant.common.TableStatus;
import com.hamadiddi.restaurant.table.entity.RestaurantTable;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RestaurantTableRepository extends JpaRepository<RestaurantTable, Long> {

    boolean existsByTableNumberIgnoreCase(String tableNumber);

    boolean existsByTableNumberIgnoreCaseAndIdNot(String tableNumber, Long id);

    boolean existsByQrCode(String qrCode);

    Optional<RestaurantTable> findByQrCode(String qrCode);

    Optional<RestaurantTable> findByQrCodeIgnoreCase(String qrCode);

    Optional<RestaurantTable> findByTableNumberIgnoreCase(String tableNumber);

    long countByStatus(TableStatus status);
}
