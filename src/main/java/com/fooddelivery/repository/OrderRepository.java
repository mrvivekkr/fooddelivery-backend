package com.fooddelivery.repository;

import com.fooddelivery.model.Order;
import com.fooddelivery.model.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    @Query("SELECT o FROM Order o WHERE o.customer.id = :customerId " +
            "AND (:status IS NULL OR o.status = :status) " +
            "AND (cast(:startDate as timestamp) IS NULL OR o.date >= :startDate) " +
            "AND (cast(:endDate as timestamp) IS NULL OR o.date <= :endDate)")
    Page<Order> findByCustomerWithFilters(
            @Param("customerId") Long customerId,
            @Param("status") OrderStatus status,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable
    );
    
    @Query("SELECT o FROM Order o WHERE o.restaurant.id = :restaurantId " +
           "AND (:status IS NULL OR o.status = :status) " +
           "AND (cast(:startDate as timestamp) IS NULL OR o.date >= :startDate) " +
           "AND (cast(:endDate as timestamp) IS NULL OR o.date <= :endDate)")
    Page<Order> findByRestaurantWithFilters(
        @Param("restaurantId") Long restaurantId,
        @Param("status") OrderStatus status,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate,
        Pageable pageable
    );
}

