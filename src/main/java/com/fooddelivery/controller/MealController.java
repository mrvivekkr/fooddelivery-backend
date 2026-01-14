package com.fooddelivery.controller;

import com.fooddelivery.dto.MealRequest;
import com.fooddelivery.dto.MealResponse;
import com.fooddelivery.dto.PageResponse;
import com.fooddelivery.model.User;
import com.fooddelivery.security.CurrentUser;
import com.fooddelivery.service.MealService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Meals", description = "APIs for managing restaurant meals")
public class MealController {
    private final MealService mealService;

    @PostMapping
    @PreAuthorize("hasAuthority(T(com.fooddelivery.constants.RoleConstants).RESTAURANT_OWNER) or hasAuthority(T(com.fooddelivery.constants.RoleConstants).ADMIN)")
    @Operation(summary = "Create meal", description = "Creates a new meal for a restaurant (Restaurant Owner or Admin)")
    public ResponseEntity<MealResponse> createMeal(
            @PathVariable Long restaurantId,
            @Valid @RequestBody MealRequest request,
            @CurrentUser User user) {
        return ResponseEntity.status(HttpStatus.CREATED).body(mealService.createMeal(restaurantId, request, user));
    }

    @GetMapping
    @Operation(summary = "Get meals by restaurant", description = "Returns paginated meals for a specific restaurant (public endpoint). Default: page=0, size=20, sortBy=name, sortDir=asc")
    public ResponseEntity<PageResponse<MealResponse>> getMealsByRestaurant(
            @PathVariable Long restaurantId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        return ResponseEntity.ok(mealService.getMealsByRestaurant(restaurantId, page, size, sortBy, sortDir));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get meal by ID", description = "Returns meal details by ID (public endpoint)")
    public ResponseEntity<MealResponse> getMealById(@PathVariable Long id) {
        return ResponseEntity.ok(mealService.getMealById(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority(T(com.fooddelivery.constants.RoleConstants).RESTAURANT_OWNER) or hasAuthority(T(com.fooddelivery.constants.RoleConstants).ADMIN)")
    @Operation(summary = "Update meal", description = "Updates meal details (Restaurant Owner or Admin)")
    public ResponseEntity<MealResponse> updateMeal(
            @PathVariable Long id,
            @Valid @RequestBody MealRequest request,
            @CurrentUser User user) {
        return ResponseEntity.ok(mealService.updateMeal(id, request, user));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority(T(com.fooddelivery.constants.RoleConstants).RESTAURANT_OWNER) or hasAuthority(T(com.fooddelivery.constants.RoleConstants).ADMIN)")
    @Operation(summary = "Delete meal", description = "Deletes a meal (Restaurant Owner or Admin)")
    public ResponseEntity<Void> deleteMeal(@PathVariable Long id, @CurrentUser User user) {
        mealService.deleteMeal(id, user);
        return ResponseEntity.noContent().build();
    }
}

