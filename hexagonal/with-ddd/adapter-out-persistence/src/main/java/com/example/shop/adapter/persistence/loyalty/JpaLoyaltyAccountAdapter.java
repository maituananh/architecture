package com.example.shop.adapter.persistence.loyalty;

import com.example.shop.loyalty.application.port.out.LoyaltyAccountRepository;
import com.example.shop.loyalty.domain.CustomerId;
import com.example.shop.loyalty.domain.LoyaltyAccount;
import com.example.shop.loyalty.domain.OrderReference;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;

@Repository
class JpaLoyaltyAccountAdapter implements LoyaltyAccountRepository {

    private final LoyaltyAccountJpaRepository accounts;

    JpaLoyaltyAccountAdapter(LoyaltyAccountJpaRepository accounts) {
        this.accounts = accounts;
    }

    @Override
    public Optional<LoyaltyAccount> find(CustomerId customerId) {
        return accounts.findById(customerId.value()).map(JpaLoyaltyAccountAdapter::toDomain);
    }

    @Override
    public LoyaltyAccount lockOrOpen(CustomerId customerId) {
        accounts.openIfAbsent(customerId.value());
        return toDomain(accounts.findForUpdate(customerId.value()));
    }

    @Override
    public void save(LoyaltyAccount account) {
        LoyaltyAccountJpaEntity entity =
                accounts.findById(account.customerId().value()).orElseThrow();
        account.pointsByOrder()
                .forEach((order, points) -> entity.pointsByOrder.put(order.value(), points));
    }

    private static LoyaltyAccount toDomain(LoyaltyAccountJpaEntity entity) {
        Map<OrderReference, Long> points =
                entity.pointsByOrder.entrySet().stream()
                        .collect(
                                Collectors.toMap(
                                        entry -> new OrderReference(entry.getKey()),
                                        Map.Entry::getValue));
        return LoyaltyAccount.restore(new CustomerId(entity.customerEmail), points);
    }
}
