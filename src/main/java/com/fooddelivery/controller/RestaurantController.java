package com.fooddelivery.controller;

import com.fooddelivery.dto.RestaurantRequest;
import com.fooddelivery.dto.RestaurantResponse;
import com.fooddelivery.model.User;
import com.fooddelivery.security.CurrentUser;
import com.fooddelivery.service.RestaurantService;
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
@RequestMapping("/api/restaurants")
@RequiredArgsConstructor
@Tag(name = "Restaurants", description = "APIs for managing restaurants")
public class RestaurantController {
    private final RestaurantService restaurantService;

    @PostMapping
    @PreAuthorize("hasAuthority(T(com.fooddelivery.constants.RoleConstants).RESTAURANT_OWNER) or hasAuthority(T(com.fooddelivery.constants.RoleConstants).ADMIN)")
    @Operation(summary = "Create restaurant", description = "Creates a new restaurant (Restaurant Owner or Admin)")
    public ResponseEntity<RestaurantResponse> createRestaurant(
            @Valid @RequestBody RestaurantRequest request,
            @CurrentUser User user) {
        return ResponseEntity.status(HttpStatus.CREATED).body(restaurantService.createRestaurant(request, user));
    }

    @GetMapping
    @Operation(summary = "Get all restaurants", description = "Returns a list of all restaurants (public endpoint)")
    public ResponseEntity<List<RestaurantResponse>> getAllRestaurants() {
        return ResponseEntity.ok(restaurantService.getAllRestaurants());
    }

    @GetMapping("/my-restaurants")
    @PreAuthorize("hasAuthority(T(com.fooddelivery.constants.RoleConstants).RESTAURANT_OWNER)")
    @Operation(summary = "Get my restaurants", description = "Returns restaurants owned by the authenticated user")
    public ResponseEntity<List<RestaurantResponse>> getMyRestaurants(@CurrentUser User user) {
        return ResponseEntity.ok(restaurantService.getRestaurantsByOwner(user));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get restaurant by ID", description = "Returns restaurant details by ID (public endpoint)")
    public ResponseEntity<RestaurantResponse> getRestaurantById(@PathVariable Long id) {
        return ResponseEntity.ok(restaurantService.getRestaurantById(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority(T(com.fooddelivery.constants.RoleConstants).RESTAURANT_OWNER) or hasAuthority(T(com.fooddelivery.constants.RoleConstants).ADMIN)")
    @Operation(summary = "Update restaurant", description = "Updates restaurant details (Restaurant Owner or Admin)")
    public ResponseEntity<RestaurantResponse> updateRestaurant(
            @PathVariable Long id,
            @Valid @RequestBody RestaurantRequest request,
            @CurrentUser User user) {
        return ResponseEntity.ok(restaurantService.updateRestaurant(id, request, user));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority(T(com.fooddelivery.constants.RoleConstants).RESTAURANT_OWNER) or hasAuthority(T(com.fooddelivery.constants.RoleConstants).ADMIN)")
    @Operation(summary = "Delete restaurant", description = "Deletes a restaurant (Restaurant Owner or Admin)")
    public ResponseEntity<Void> deleteRestaurant(@PathVariable Long id, @CurrentUser User user) {
        restaurantService.deleteRestaurant(id, user);
        return ResponseEntity.noContent().build();
    }
}

