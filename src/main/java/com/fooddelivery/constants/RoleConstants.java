package com.fooddelivery.constants;

import com.fooddelivery.model.User.Role;

public class RoleConstants {
    public static final String CUSTOMER = Role.CUSTOMER.name();
    public static final String RESTAURANT_OWNER = Role.RESTAURANT_OWNER.name();
    public static final String ADMIN = Role.ADMIN.name();
    
    private RoleConstants() {
        // Utility class - prevent instantiation
    }
}

