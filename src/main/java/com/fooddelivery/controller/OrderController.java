package com.fooddelivery.controller;

import com.fooddelivery.dto.OrderRequest;
import com.fooddelivery.dto.OrderResponse;
import com.fooddelivery.dto.OrderStatusUpdateRequest;
import com.fooddelivery.dto.PageResponse;
import com.fooddelivery.model.OrderStatus;
import com.fooddelivery.model.User;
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

import java.time.LocalDate;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "APIs for managing orders")
public class OrderController {
    private final OrderService orderService;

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
    @Operation(summary = "Get my orders", description = "Returns paginated orders for the authenticated customer with optional date range, status filter, and sorting. Default: page=0, size=20, sortBy=date, sortDir=desc")
    public ResponseEntity<PageResponse<OrderResponse>> getMyOrders(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "date") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @CurrentUser User user) {
        return ResponseEntity.ok(orderService.getOrdersByCustomer(user, startDate, endDate, status, page, size, sortBy, sortDir));
    }

    @GetMapping("/restaurant/{restaurantId}")
    @PreAuthorize("hasAuthority(T(com.fooddelivery.constants.RoleConstants).RESTAURANT_OWNER) or hasAuthority(T(com.fooddelivery.constants.RoleConstants).ADMIN)")
    @Operation(summary = "Get restaurant orders", description = "Returns paginated orders for a specific restaurant with optional date range, status filter, and sorting (Restaurant Owner or Admin). Default: page=0, size=20, sortBy=date, sortDir=desc")
    public ResponseEntity<PageResponse<OrderResponse>> getRestaurantOrders(
            @PathVariable Long restaurantId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "date") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @CurrentUser User user) {
        return ResponseEntity.ok(orderService.getOrdersByRestaurant(restaurantId, user, startDate, endDate, status, page, size, sortBy, sortDir));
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

