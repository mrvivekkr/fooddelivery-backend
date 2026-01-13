package com.fooddelivery.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class OrderItemResponse {
    private Long id;
    private Long mealId;
    private String mealName;
    private Integer quantity;
    private BigDecimal price;
}


