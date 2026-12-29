package com.example.shop.loyalty.application.service;

import com.example.shop.application.TransactionRunner;
import com.example.shop.loyalty.application.port.in.GetLoyaltyPointsUseCase;
import com.example.shop.loyalty.application.port.out.LoyaltyAccountRepository;
import com.example.shop.loyalty.application.view.LoyaltyView;
import com.example.shop.loyalty.domain.CustomerId;
import com.example.shop.loyalty.domain.LoyaltyAccount;

public class GetLoyaltyPointsService implements GetLoyaltyPointsUseCase {

    private final LoyaltyAccountRepository accounts;
    private final TransactionRunner transaction;

    public GetLoyaltyPointsService(
            LoyaltyAccountRepository accounts, TransactionRunner transaction) {
        this.accounts = accounts;
        this.transaction = transaction;
    }

    /** Khách chưa có đơn nào thì chưa có tài khoản: trả 0 điểm, không phải lỗi. */
    @Override
    public LoyaltyView getPoints(String customerEmail) {
        long points =
                transaction.call(
                        () ->
                                accounts.find(new CustomerId(customerEmail))
                                        .map(LoyaltyAccount::balance)
                                        .orElse(0L));
        return new LoyaltyView(customerEmail, points);
    }
}
