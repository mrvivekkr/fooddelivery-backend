package com.fooddelivery.dto;

import com.fooddelivery.model.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
public class OrderResponse {
    private Long id;
    private Long customerId;
    private String customerName;
    private Long restaurantId;
    private String restaurantName;
    private List<OrderItemResponse> items;
    private LocalDateTime date;
    private BigDecimal totalAmount;
    private OrderStatus status;
    private BigDecimal tipAmount;
    private String couponCode;
    private BigDecimal discountAmount;
}


