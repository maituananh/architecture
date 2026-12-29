package com.example.shop.loyalty.application.service;

import com.example.shop.application.TransactionRunner;
import com.example.shop.loyalty.application.port.in.UpdateLoyaltyPointsUseCase;
import com.example.shop.loyalty.application.port.out.LoyaltyAccountRepository;
import com.example.shop.loyalty.domain.CustomerId;
import com.example.shop.loyalty.domain.LoyaltyAccount;
import com.example.shop.loyalty.domain.OrderReference;
import com.example.shop.ordering.api.OrderCancelledNotice;
import com.example.shop.ordering.api.OrderConfirmedNotice;
import com.example.shop.sharedkernel.Money;
import java.util.function.Consumer;

/** Mỗi lần chỉ sửa đúng một aggregate, trong transaction riêng của nó. */
public class UpdateLoyaltyPointsService implements UpdateLoyaltyPointsUseCase {

    private final LoyaltyAccountRepository accounts;
    private final TransactionRunner transaction;

    public UpdateLoyaltyPointsService(
            LoyaltyAccountRepository accounts, TransactionRunner transaction) {
        this.accounts = accounts;
        this.transaction = transaction;
    }

    @Override
    public void orderConfirmed(OrderConfirmedNotice notice) {
        update(
                notice.customerEmail(),
                account ->
                        account.earn(
                                new OrderReference(notice.orderNumber()),
                                new Money(notice.total())));
    }

    @Override
    public void orderCancelled(OrderCancelledNotice notice) {
        update(
                notice.customerEmail(),
                account -> account.revoke(new OrderReference(notice.orderNumber())));
    }

    private void update(String customerEmail, Consumer<LoyaltyAccount> change) {
        transaction.call(
                () -> {
                    LoyaltyAccount account = accounts.lockOrOpen(new CustomerId(customerEmail));
                    change.accept(account);
                    accounts.save(account);
                    return null;
                });
    }
}
