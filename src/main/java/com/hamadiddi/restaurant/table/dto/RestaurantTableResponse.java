package com.hamadiddi.restaurant.table.dto;

import com.hamadiddi.restaurant.common.TableStatus;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class RestaurantTableResponse {
    private Long id;
    private String tableNumber;
    private String qrCode;
    private String qrLink;
    private TableStatus status;
}