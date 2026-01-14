package com.fooddelivery.service;

import com.fooddelivery.dto.MealRequest;
import com.fooddelivery.dto.MealResponse;
import com.fooddelivery.dto.PageResponse;
import com.fooddelivery.exception.ResourceNotFoundException;
import com.fooddelivery.exception.UnauthorizedException;
import com.fooddelivery.model.Meal;
import com.fooddelivery.model.Restaurant;
import com.fooddelivery.model.User;
import com.fooddelivery.repository.MealRepository;
import com.fooddelivery.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MealService {
    private final MealRepository mealRepository;
    private final RestaurantRepository restaurantRepository;

    @Transactional
    public MealResponse createMeal(Long restaurantId, MealRequest request, User user) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        // Allow ADMIN or restaurant owner
        if (!user.getRole().equals(User.Role.ADMIN) && !restaurant.getOwner().getId().equals(user.getId())) {
            throw new UnauthorizedException("You can only add meals to your own restaurants");
        }

        Meal meal = new Meal();
        meal.setName(request.getName());
        meal.setDescription(request.getDescription());
        meal.setPrice(request.getPrice());
        meal.setRestaurant(restaurant);

        meal = mealRepository.save(meal);
        return toResponse(meal);
    }

    public List<MealResponse> getMealsByRestaurant(Long restaurantId) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        List<Meal> meals = mealRepository.findByRestaurant(restaurant);
        return meals.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public PageResponse<MealResponse> getMealsByRestaurant(Long restaurantId, int page, int size, String sortBy, String sortDir) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        Sort.Direction direction = "asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(direction, sortBy));

        Page<Meal> mealPage = mealRepository.findByRestaurant(restaurant, pageRequest);

        List<MealResponse> content = mealPage.getContent().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());

        return new PageResponse<>(
                content,
                mealPage.getNumber(),
                mealPage.getSize(),
                mealPage.hasNext()
        );
    }

    public MealResponse getMealById(Long id) {
        Meal meal = mealRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Meal not found"));
        return toResponse(meal);
    }

    @Transactional
    public MealResponse updateMeal(Long id, MealRequest request, User user) {
        Meal meal = mealRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Meal not found"));

        // Allow ADMIN or restaurant owner
        if (!user.getRole().equals(User.Role.ADMIN) && !meal.getRestaurant().getOwner().getId().equals(user.getId())) {
            throw new UnauthorizedException("You can only update meals from your own restaurants");
        }

        meal.setName(request.getName());
        meal.setDescription(request.getDescription());
        meal.setPrice(request.getPrice());
        meal = mealRepository.save(meal);
        return toResponse(meal);
    }

    @Transactional
    public void deleteMeal(Long id, User user) {
        Meal meal = mealRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Meal not found"));

        // Allow ADMIN or restaurant owner
        if (!user.getRole().equals(User.Role.ADMIN) && !meal.getRestaurant().getOwner().getId().equals(user.getId())) {
            throw new UnauthorizedException("You can only delete meals from your own restaurants");
        }

        mealRepository.delete(meal);
    }

    private MealResponse toResponse(Meal meal) {
        return new MealResponse(
                meal.getId(),
                meal.getName(),
                meal.getDescription(),
                meal.getPrice(),
                meal.getRestaurant().getId(),
                meal.getRestaurant().getName()
        );
    }
}

