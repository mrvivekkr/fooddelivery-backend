package com.fooddelivery.controller;

import com.fooddelivery.dto.OrderRequest;
import com.fooddelivery.dto.OrderResponse;
import com.fooddelivery.dto.OrderStatusUpdateRequest;
import com.fooddelivery.exception.ResourceNotFoundException;
import com.fooddelivery.exception.UnauthorizedException;
import com.fooddelivery.model.OrderStatus;
import com.fooddelivery.model.Restaurant;
import com.fooddelivery.model.User;
import com.fooddelivery.repository.RestaurantRepository;
import com.fooddelivery.security.CurrentUser;
import com.fooddelivery.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "APIs for managing orders")
public class OrderController {
    private final OrderService orderService;
    private final RestaurantRepository restaurantRepository;

    @PostMapping
    @PreAuthorize("hasAuthority(T(com.fooddelivery.constants.RoleConstants).CUSTOMER)")
    @Operation(summary = "Create order", description = "Creates a new order (Customer only)")
    public ResponseEntity<OrderResponse> createOrder(
            @Valid @RequestBody OrderRequest request,
            @CurrentUser User user) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.createOrder(request, user));
    }

    @GetMapping("/my-orders")
    @PreAuthorize("hasAuthority(T(com.fooddelivery.constants.RoleConstants).CUSTOMER)")
    @Operation(summary = "Get my orders", description = "Returns orders for the authenticated customer with optional date and status filters")
    public ResponseEntity<List<OrderResponse>> getMyOrders(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(required = false) OrderStatus status,
            @CurrentUser User user) {
        return ResponseEntity.ok(orderService.getOrdersByCustomer(user, startDate, endDate, status));
    }

    @GetMapping("/restaurant/{restaurantId}")
    @PreAuthorize("hasAuthority(T(com.fooddelivery.constants.RoleConstants).RESTAURANT_OWNER)")
    @Operation(summary = "Get restaurant orders", description = "Returns orders for a specific restaurant with optional date and status filters (Restaurant Owner only)")
    public ResponseEntity<List<OrderResponse>> getRestaurantOrders(
            @PathVariable Long restaurantId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(required = false) OrderStatus status,
            @CurrentUser User user) {
        // Get restaurant and verify ownership
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
        if (!restaurant.getOwner().getId().equals(user.getId())) {
            throw new UnauthorizedException("You can only view orders for your own restaurants");
        }
        return ResponseEntity.ok(orderService.getOrdersByRestaurant(restaurant, startDate, endDate, status));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get order by ID", description = "Returns order details by ID")
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderById(id));
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Update order status", description = "Updates the status of an order based on role and current status")
    public ResponseEntity<OrderResponse> updateOrderStatus(
            @PathVariable Long id,
            @Valid @RequestBody OrderStatusUpdateRequest request,
            @CurrentUser User user) {
        return ResponseEntity.ok(orderService.updateOrderStatus(id, request, user));
    }
}

