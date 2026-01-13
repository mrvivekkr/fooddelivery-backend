package com.fooddelivery.repository;

import com.fooddelivery.model.BlockedUser;
import com.fooddelivery.model.Restaurant;
import com.fooddelivery.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BlockedUserRepository extends JpaRepository<BlockedUser, Long> {
    Optional<BlockedUser> findByRestaurantAndUser(Restaurant restaurant, User user);
    boolean existsByRestaurantAndUser(Restaurant restaurant, User user);
}


