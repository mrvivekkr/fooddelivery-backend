package com.fooddelivery.controller;

import com.fooddelivery.model.User;
import com.fooddelivery.security.CurrentUser;
import com.fooddelivery.service.BlockedUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/restaurants/{restaurantId}/blocked-users")
@RequiredArgsConstructor
public class BlockedUserController {
    private final BlockedUserService blockedUserService;

    @PostMapping("/{userId}")
    @PreAuthorize("hasAuthority(T(com.fooddelivery.constants.RoleConstants).RESTAURANT_OWNER)")
    public ResponseEntity<Void> blockUser(
            @PathVariable Long restaurantId,
            @PathVariable Long userId,
            @CurrentUser User user) {
        blockedUserService.blockUser(restaurantId, userId, user);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/{userId}")
    @PreAuthorize("hasAuthority(T(com.fooddelivery.constants.RoleConstants).RESTAURANT_OWNER)")
    public ResponseEntity<Void> unblockUser(
            @PathVariable Long restaurantId,
            @PathVariable Long userId,
            @CurrentUser User user) {
        blockedUserService.unblockUser(restaurantId, userId, user);
        return ResponseEntity.noContent().build();
    }
}


