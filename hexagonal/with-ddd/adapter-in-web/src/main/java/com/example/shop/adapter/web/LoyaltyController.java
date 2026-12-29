package com.example.shop.adapter.web;

import com.example.shop.adapter.web.dto.LoyaltyResponse;
import com.example.shop.loyalty.application.port.in.GetLoyaltyPointsUseCase;
import com.example.shop.loyalty.application.view.LoyaltyView;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/loyalty")
public class LoyaltyController {

    private final GetLoyaltyPointsUseCase getPoints;

    public LoyaltyController(GetLoyaltyPointsUseCase getPoints) {
        this.getPoints = getPoints;
    }

    @GetMapping
    public LoyaltyResponse points(@RequestParam String email) {
        LoyaltyView view = getPoints.getPoints(email);
        return new LoyaltyResponse(view.customerEmail(), view.points());
    }
}
