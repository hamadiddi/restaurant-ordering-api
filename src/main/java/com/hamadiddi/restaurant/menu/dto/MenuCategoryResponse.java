package com.hamadiddi.restaurant.menu.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class MenuCategoryResponse {
    private Long id;
    private String name;
    private String description;
    private Boolean active;
}
