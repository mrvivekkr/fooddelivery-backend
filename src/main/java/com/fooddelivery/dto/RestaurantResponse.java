package com.fooddelivery.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RestaurantResponse {
    private Long id;
    private String name;
    private String description;
    private Long ownerId;
    private String ownerName;
}

