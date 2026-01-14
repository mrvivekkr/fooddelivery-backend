package com.fooddelivery.service;

import com.fooddelivery.dto.*;
import com.fooddelivery.exception.BadRequestException;
import com.fooddelivery.exception.ResourceNotFoundException;
import com.fooddelivery.exception.UnauthorizedException;
import com.fooddelivery.model.*;
import com.fooddelivery.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final RestaurantRepository restaurantRepository;
    private final MealRepository mealRepository;
    private final CouponRepository couponRepository;
    private final BlockedUserRepository blockedUserRepository;

    @Transactional
    public OrderResponse createOrder(OrderRequest request, User customer) {
        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        // Check if user is blocked
        if (blockedUserRepository.existsByRestaurantAndUser(restaurant, customer)) {
            throw new BadRequestException("You are blocked from ordering from this restaurant");
        }

        Order order = new Order();
        order.setCustomer(customer);
        order.setRestaurant(restaurant);
        order.setDate(LocalDateTime.now());
        order.setStatus(OrderStatus.PLACED);
        order.setTipAmount(request.getTipAmount() != null ? request.getTipAmount() : BigDecimal.ZERO);

        // Apply coupon if provided
        Coupon coupon = null;
        if (request.getCouponCode() != null && !request.getCouponCode().isEmpty()) {
            coupon = couponRepository.findByCode(request.getCouponCode())
                    .orElseThrow(() -> new ResourceNotFoundException("Invalid coupon code"));
            order.setCoupon(coupon);
        }

        // Create order items and calculate total
        BigDecimal subtotal = BigDecimal.ZERO;
        for (OrderItemRequest itemRequest : request.getItems()) {
            Meal meal = mealRepository.findById(itemRequest.getMealId())
                    .orElseThrow(() -> new ResourceNotFoundException("Meal not found: " + itemRequest.getMealId()));

            if (!meal.getRestaurant().getId().equals(restaurant.getId())) {
                throw new BadRequestException("All meals must be from the same restaurant");
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setMeal(meal);
            orderItem.setQuantity(itemRequest.getQuantity());
            orderItem.setPrice(meal.getPrice());
            order.getItems().add(orderItem);

            subtotal = subtotal.add(meal.getPrice().multiply(BigDecimal.valueOf(itemRequest.getQuantity())));
        }

        // Apply discount if coupon exists
        BigDecimal discountAmount = BigDecimal.ZERO;
        if (coupon != null) {
            discountAmount = subtotal.multiply(coupon.getDiscountPercentage()).divide(BigDecimal.valueOf(100));
        }

        order.setTotalAmount(subtotal.subtract(discountAmount).add(order.getTipAmount()));

        order = orderRepository.save(order);
        return toResponse(order);
    }

    public PageResponse<OrderResponse> getOrdersByCustomer(User customer,
                                                           LocalDate startDate, LocalDate endDate,
                                                           OrderStatus status,
                                                           int page, int size, String sortBy, String sortDir) {
        Sort.Direction direction = "asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        
        // Create PageRequest with sorting
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(direction, sortBy));
        
        // Fetch orders with pagination and sorting
        // If startDate is 2026-01-15, we want to search from 2026-01-15T00:00:00
        LocalDateTime startDateTime = (startDate != null) ? startDate.atStartOfDay() : null;

        // If endDate is 2026-01-15, we want to search until 2026-01-15T23:59:59.999999
        LocalDateTime endDateTime = (endDate != null) ? endDate.atTime(LocalTime.MAX) : null;
        Page<Order> orderPage = orderRepository.findByCustomerWithFilters(
                customer.getId(),
                status,
                startDateTime,
                endDateTime,
                pageRequest);
        
        // Convert to response DTOs
        List<OrderResponse> content = orderPage.getContent().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        
        return new PageResponse<>(
                content,
                orderPage.getNumber(),
                orderPage.getSize(),
                orderPage.hasNext()
        );
    }

    public PageResponse<OrderResponse> getOrdersByRestaurant(Long restaurantId, User user,
                                                             LocalDate startDate, LocalDate endDate,
                                                             OrderStatus status,
                                                             int page, int size, String sortBy, String sortDir) {
        // Get restaurant and verify access
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
        
        // Verify authorization: Allow ADMIN to view any restaurant's orders, 
        // or restaurant owner to view their own restaurant's orders
        if (!user.getRole().equals(User.Role.ADMIN) && !restaurant.getOwner().getId().equals(user.getId())) {
            throw new UnauthorizedException("You can only view orders for your own restaurants");
        }
        
        Sort.Direction direction = "asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        
        // Create PageRequest with sorting
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(direction, sortBy));
        
        // Convert LocalDate to LocalDateTime for date range filtering
        // If startDate is 2026-01-15, we want to search from 2026-01-15T00:00:00
        LocalDateTime startDateTime = (startDate != null) ? startDate.atStartOfDay() : null;
        
        // If endDate is 2026-01-15, we want to search until 2026-01-15T23:59:59.999999
        LocalDateTime endDateTime = (endDate != null) ? endDate.atTime(LocalTime.MAX) : null;
        
        // Fetch orders with pagination and sorting
        Page<Order> orderPage = orderRepository.findByRestaurantWithFilters(
                restaurant.getId(),
                status,
                startDateTime,
                endDateTime,
                pageRequest);
        
        // Convert to response DTOs
        List<OrderResponse> content = orderPage.getContent().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        
        return new PageResponse<>(
                content,
                orderPage.getNumber(),
                orderPage.getSize(),
                orderPage.hasNext()
        );
    }

    public OrderResponse getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        return toResponse(order);
    }

    @Transactional
    public OrderResponse updateOrderStatus(Long id, OrderStatusUpdateRequest request, User user) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        OrderStatus newStatus = request.getStatus();
        OrderStatus currentStatus = order.getStatus();

        // Validate status transition based on user role
        if (user.getRole() == User.Role.CUSTOMER) {
            // Customers can only cancel or mark as received
            if (newStatus == OrderStatus.CANCELED && currentStatus == OrderStatus.PLACED) {
                order.setStatus(newStatus);
            } else if (newStatus == OrderStatus.RECEIVED && currentStatus == OrderStatus.DELIVERED) {
                order.setStatus(newStatus);
            } else {
                throw new BadRequestException("Invalid status transition for customer");
            }
        } else if (user.getRole() == User.Role.RESTAURANT_OWNER) {
            // Restaurant owners can cancel, process, mark in route, or mark delivered
            if (!order.getRestaurant().getOwner().getId().equals(user.getId())) {
                throw new UnauthorizedException("You can only update orders for your own restaurants");
            }

            if (newStatus == OrderStatus.CANCELED && (currentStatus == OrderStatus.PLACED || currentStatus == OrderStatus.PROCESSING)) {
                order.setStatus(newStatus);
            } else if (newStatus == OrderStatus.PROCESSING && currentStatus == OrderStatus.PLACED) {
                order.setStatus(newStatus);
            } else if (newStatus == OrderStatus.IN_ROUTE && currentStatus == OrderStatus.PROCESSING) {
                order.setStatus(newStatus);
            } else if (newStatus == OrderStatus.DELIVERED && currentStatus == OrderStatus.IN_ROUTE) {
                order.setStatus(newStatus);
            } else {
                throw new BadRequestException("Invalid status transition");
            }
        } else {
            throw new UnauthorizedException("Unauthorized");
        }

        order = orderRepository.save(order);
        return toResponse(order);
    }

    private OrderResponse toResponse(Order order) {
        BigDecimal discountAmount = BigDecimal.ZERO;
        if (order.getCoupon() != null) {
            BigDecimal subtotal = order.getItems().stream()
                    .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            discountAmount = subtotal.multiply(order.getCoupon().getDiscountPercentage()).divide(BigDecimal.valueOf(100));
        }

        return new OrderResponse(
                order.getId(),
                order.getCustomer().getId(),
                order.getCustomer().getName(),
                order.getRestaurant().getId(),
                order.getRestaurant().getName(),
                order.getItems().stream().map(this::toItemResponse).collect(Collectors.toList()),
                order.getDate(),
                order.getTotalAmount(),
                order.getStatus(),
                order.getTipAmount() != null ? order.getTipAmount() : BigDecimal.ZERO,
                order.getCoupon() != null ? order.getCoupon().getCode() : null,
                discountAmount
        );
    }

    private OrderItemResponse toItemResponse(OrderItem item) {
        return new OrderItemResponse(
                item.getId(),
                item.getMeal().getId(),
                item.getMeal().getName(),
                item.getQuantity(),
                item.getPrice()
        );
    }
}

