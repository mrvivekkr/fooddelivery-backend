package com.fooddelivery.repository;

import com.fooddelivery.model.Order;
import com.fooddelivery.model.OrderStatus;
import com.fooddelivery.model.Restaurant;
import com.fooddelivery.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    @Query("SELECT o FROM Order o WHERE o.customer = :customer " +
           "AND (:startDate IS NULL OR o.date >= :startDate) " +
           "AND (:endDate IS NULL OR o.date <= :endDate) " +
           "AND (:status IS NULL OR o.status = :status)")
    List<Order> findListByCustomerWithFilters(
        @Param("customer") User customer,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate,
        @Param("status") OrderStatus status
    );

    @Query("SELECT o FROM Order o WHERE o.customer.id = :customerId " +
           "AND (:status IS NULL OR o.status = :status)")
    Page<Order> findByCustomerWithFilters(
        @Param("customerId") Long customerId,
        @Param("status") OrderStatus status,
        Pageable pageable
    );
    
    @Query("SELECT o FROM Order o WHERE o.restaurant = :restaurant " +
           "AND (:startDate IS NULL OR o.date >= :startDate) " +
           "AND (:endDate IS NULL OR o.date <= :endDate) " +
           "AND (:status IS NULL OR o.status = :status)")
    List<Order> findListByRestaurantWithFilters(
        @Param("restaurant") Restaurant restaurant,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate,
        @Param("status") OrderStatus status
    );
    
    @Query("SELECT o FROM Order o WHERE o.restaurant.id = :restaurantId " +
           "AND (:status IS NULL OR o.status = :status)")
    Page<Order> findByRestaurantWithFilters(
        @Param("restaurantId") Long restaurantId,
        @Param("status") OrderStatus status,
        Pageable pageable
    );
}

