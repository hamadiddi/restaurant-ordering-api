package com.hamadiddi.restaurant.table.service;

import com.hamadiddi.restaurant.table.entity.RestaurantTable;
import com.hamadiddi.restaurant.table.repository.RestaurantTableRepository;

import com.hamadiddi.restaurant.common.TableStatus;
import com.hamadiddi.restaurant.exception.BadRequestException;
import com.hamadiddi.restaurant.exception.ResourceNotFoundException;
import com.hamadiddi.restaurant.table.dto.CreateTableRequest;
import com.hamadiddi.restaurant.table.dto.RestaurantTableResponse;
import com.hamadiddi.restaurant.table.dto.UpdateTableRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RestaurantTableService {

    private final RestaurantTableRepository tableRepository;

    private static final String CUSTOMER_MENU_PATH = "/";

    public RestaurantTableResponse createTable(CreateTableRequest request) {

        if (request.getTableNumber() == null || request.getTableNumber().isBlank()) {
            throw new BadRequestException("Table number is required");
        }

        String tableNumber = request.getTableNumber().trim().toUpperCase();

        if (tableRepository.existsByTableNumberIgnoreCase(tableNumber)) {
            throw new BadRequestException("Table number already exists");
        }

        String qrCode = generateUniqueQrCode();

        RestaurantTable table = RestaurantTable.builder()
                .tableNumber(tableNumber)
                .qrCode(qrCode)
                .status(TableStatus.AVAILABLE)
                .build();

        RestaurantTable saved = tableRepository.save(table);

        return mapToResponse(saved);
    }

    public List<RestaurantTableResponse> getAllTables() {
        return tableRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public RestaurantTableResponse getTableById(Long id) {
        return mapToResponse(findTableById(id));
    }

    public RestaurantTableResponse getTableByQrCode(String qrCode) {
        RestaurantTable table = tableRepository.findByQrCodeIgnoreCase(qrCode.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Invalid QR code"));

        return mapToResponse(table);
    }

    public RestaurantTableResponse getTableByNumber(String tableNumber) {
        RestaurantTable table = tableRepository.findByTableNumberIgnoreCase(tableNumber.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Table not found"));

        return mapToResponse(table);
    }

    public RestaurantTableResponse changeTableStatus(Long id, TableStatus status) {
        RestaurantTable table = findTableById(id);

        table.setStatus(status);

        RestaurantTable saved = tableRepository.save(table);

        return mapToResponse(saved);
    }

    public RestaurantTableResponse updateTable(Long id, UpdateTableRequest request) {
        RestaurantTable table = findTableById(id);
        String tableNumber = request.getTableNumber().trim().toUpperCase();

        if (tableRepository.existsByTableNumberIgnoreCaseAndIdNot(tableNumber, id)) {
            throw new BadRequestException("Table number already exists");
        }

        table.setTableNumber(tableNumber);

        return mapToResponse(tableRepository.save(table));
    }

    public void deleteTable(Long id) {
        RestaurantTable table = findTableById(id);
        tableRepository.delete(table);
    }

    private RestaurantTable findTableById(Long id) {
        return tableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found"));
    }

    private RestaurantTableResponse mapToResponse(RestaurantTable table) {
        return RestaurantTableResponse.builder()
                .id(table.getId())
                .tableNumber(table.getTableNumber())
                .qrCode(table.getQrCode())
                .qrLink(generateQrLink(table.getQrCode()))
                .status(table.getStatus())
                .build();
    }

    private String generateQrLink(String qrCode) {
        return CUSTOMER_MENU_PATH + "?qrCode=" + qrCode;
    }

    private String generateUniqueQrCode() {
        String qrCode;

        do {
            qrCode = "QR-" + UUID.randomUUID()
                    .toString()
                    .substring(0, 10)
                    .toUpperCase();
        } while (tableRepository.existsByQrCode(qrCode));

        return qrCode;
    }
}
