package com.example.shop.loyalty.application.port.in;

import com.example.shop.loyalty.application.view.LoyaltyView;

public interface GetLoyaltyPointsUseCase {

    LoyaltyView getPoints(String customerEmail);
}
