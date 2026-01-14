package com.fooddelivery.service;

import com.fooddelivery.dto.RestaurantRequest;
import com.fooddelivery.dto.RestaurantResponse;
import com.fooddelivery.exception.ResourceNotFoundException;
import com.fooddelivery.exception.UnauthorizedException;
import com.fooddelivery.model.Restaurant;
import com.fooddelivery.model.User;
import com.fooddelivery.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RestaurantService {
    private final RestaurantRepository restaurantRepository;

    @Transactional
    public RestaurantResponse createRestaurant(RestaurantRequest request, User owner) {
        Restaurant restaurant = new Restaurant();
        restaurant.setName(request.getName());
        restaurant.setDescription(request.getDescription());
        restaurant.setOwner(owner);

        restaurant = restaurantRepository.save(restaurant);
        return toResponse(restaurant);
    }

    public List<RestaurantResponse> getAllRestaurants() {
        List<Restaurant> restaurants = restaurantRepository.findAll();
        return restaurants.stream()
                .map(this::toPublicResponse)
                .collect(Collectors.toList());
    }

    public List<RestaurantResponse> getRestaurantsByOwner(User owner) {
        List<Restaurant> restaurants = restaurantRepository.findByOwner(owner);
        return restaurants.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public RestaurantResponse getRestaurantById(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
        return toResponse(restaurant);
    }

    @Transactional
    public RestaurantResponse updateRestaurant(Long id, RestaurantRequest request, User user) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        // Allow ADMIN or restaurant owner
        if (!user.getRole().equals(User.Role.ADMIN) && !restaurant.getOwner().getId().equals(user.getId())) {
            throw new UnauthorizedException("You can only update your own restaurants");
        }

        restaurant.setName(request.getName());
        restaurant.setDescription(request.getDescription());
        restaurant = restaurantRepository.save(restaurant);
        return toResponse(restaurant);
    }

    @Transactional
    public void deleteRestaurant(Long id, User user) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        // Allow ADMIN or restaurant owner
        if (!user.getRole().equals(User.Role.ADMIN) && !restaurant.getOwner().getId().equals(user.getId())) {
            throw new UnauthorizedException("You can only delete your own restaurants");
        }

        restaurantRepository.delete(restaurant);
    }

    private RestaurantResponse toResponse(Restaurant restaurant) {
        return new RestaurantResponse(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getDescription(),
                restaurant.getOwner().getId(),
                restaurant.getOwner().getName()
        );
    }

    private RestaurantResponse toPublicResponse(Restaurant restaurant) {
        return new RestaurantResponse(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getDescription(),
                null,
                null
        );
    }
}

