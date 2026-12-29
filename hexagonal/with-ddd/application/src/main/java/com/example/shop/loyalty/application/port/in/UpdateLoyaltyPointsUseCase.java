package com.example.shop.loyalty.application.port.in;

import com.example.shop.ordering.api.OrderCancelledNotice;
import com.example.shop.ordering.api.OrderConfirmedNotice;

/** Cửa vào: Loyalty phản ứng với những việc đã xảy ra ở Ordering (case D28). */
public interface UpdateLoyaltyPointsUseCase {

    void orderConfirmed(OrderConfirmedNotice notice);

    void orderCancelled(OrderCancelledNotice notice);
}
