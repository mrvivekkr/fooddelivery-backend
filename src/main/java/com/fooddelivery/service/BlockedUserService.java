package com.fooddelivery.service;

import com.fooddelivery.exception.BadRequestException;
import com.fooddelivery.exception.ResourceNotFoundException;
import com.fooddelivery.exception.UnauthorizedException;
import com.fooddelivery.model.BlockedUser;
import com.fooddelivery.model.Restaurant;
import com.fooddelivery.model.User;
import com.fooddelivery.repository.BlockedUserRepository;
import com.fooddelivery.repository.RestaurantRepository;
import com.fooddelivery.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BlockedUserService {
    private final BlockedUserRepository blockedUserRepository;
    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;

    @Transactional
    public void blockUser(Long restaurantId, Long userId, User user) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        // Allow ADMIN or restaurant owner
        if (!user.getRole().equals(User.Role.ADMIN) && !restaurant.getOwner().getId().equals(user.getId())) {
            throw new UnauthorizedException("You can only block users for your own restaurants");
        }

        User userToBlock = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Prevent blocking admin users
        if (userToBlock.getRole().equals(User.Role.ADMIN)) {
            throw new BadRequestException("Admin users cannot be blocked");
        }

        if (blockedUserRepository.existsByRestaurantAndUser(restaurant, userToBlock)) {
            throw new BadRequestException("User is already blocked");
        }

        BlockedUser blockedUser = new BlockedUser();
        blockedUser.setRestaurant(restaurant);
        blockedUser.setUser(userToBlock);
        blockedUserRepository.save(blockedUser);
    }

    @Transactional
    public void unblockUser(Long restaurantId, Long userId, User user) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        // Allow ADMIN or restaurant owner
        if (!user.getRole().equals(User.Role.ADMIN) && !restaurant.getOwner().getId().equals(user.getId())) {
            throw new UnauthorizedException("You can only unblock users for your own restaurants");
        }

        User userToUnblock = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        BlockedUser blockedUser = blockedUserRepository.findByRestaurantAndUser(restaurant, userToUnblock)
                .orElseThrow(() -> new BadRequestException("User is not blocked"));

        blockedUserRepository.delete(blockedUser);
    }
}


