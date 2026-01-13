package com.fooddelivery.controller;

import com.fooddelivery.dto.MealRequest;
import com.fooddelivery.dto.MealResponse;
import com.fooddelivery.model.User;
import com.fooddelivery.security.CurrentUser;
import com.fooddelivery.service.MealService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/restaurants/{restaurantId}/meals")
@RequiredArgsConstructor
public class MealController {
    private final MealService mealService;

    @PostMapping
    @PreAuthorize("hasAuthority(T(com.fooddelivery.constants.RoleConstants).RESTAURANT_OWNER)")
    public ResponseEntity<MealResponse> createMeal(
            @PathVariable Long restaurantId,
            @Valid @RequestBody MealRequest request,
            @CurrentUser User user) {
        return ResponseEntity.status(HttpStatus.CREATED).body(mealService.createMeal(restaurantId, request, user));
    }

    @GetMapping
    public ResponseEntity<List<MealResponse>> getMealsByRestaurant(@PathVariable Long restaurantId) {
        return ResponseEntity.ok(mealService.getMealsByRestaurant(restaurantId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MealResponse> getMealById(@PathVariable Long id) {
        return ResponseEntity.ok(mealService.getMealById(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority(T(com.fooddelivery.constants.RoleConstants).RESTAURANT_OWNER)")
    public ResponseEntity<MealResponse> updateMeal(
            @PathVariable Long id,
            @Valid @RequestBody MealRequest request,
            @CurrentUser User user) {
        return ResponseEntity.ok(mealService.updateMeal(id, request, user));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority(T(com.fooddelivery.constants.RoleConstants).RESTAURANT_OWNER)")
    public ResponseEntity<Void> deleteMeal(@PathVariable Long id, @CurrentUser User user) {
        mealService.deleteMeal(id, user);
        return ResponseEntity.noContent().build();
    }
}

