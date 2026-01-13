package com.fooddelivery.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class MealResponse {
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private Long restaurantId;
    private String restaurantName;
}


