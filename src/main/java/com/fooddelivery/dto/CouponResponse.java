package com.fooddelivery.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class CouponResponse {
    private Long id;
    private String code;
    private BigDecimal discountPercentage;
}


