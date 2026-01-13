package com.fooddelivery.initializer;

import com.fooddelivery.model.Coupon;
import com.fooddelivery.repository.CouponRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class CouponDataInitializer {
    private final CouponRepository couponRepository;

    @PostConstruct
    public void init() {
        // Create SAVE10 coupon if it doesn't exist
        if (couponRepository.findByCode("SAVE10").isEmpty()) {
            Coupon save10 = new Coupon();
            save10.setCode("SAVE10");
            save10.setDiscountPercentage(new BigDecimal("10.00"));
            couponRepository.save(save10);
        }

        // Create SAVE20 coupon if it doesn't exist
        if (couponRepository.findByCode("SAVE20").isEmpty()) {
            Coupon save20 = new Coupon();
            save20.setCode("SAVE20");
            save20.setDiscountPercentage(new BigDecimal("20.00"));
            couponRepository.save(save20);
        }
    }
}

