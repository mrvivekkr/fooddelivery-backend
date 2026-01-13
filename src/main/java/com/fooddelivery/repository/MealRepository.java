package com.fooddelivery.repository;

import com.fooddelivery.model.Meal;
import com.fooddelivery.model.Restaurant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MealRepository extends JpaRepository<Meal, Long> {
    Page<Meal> findByRestaurant(Restaurant restaurant, Pageable pageable);
    java.util.List<Meal> findByRestaurant(Restaurant restaurant);
}

