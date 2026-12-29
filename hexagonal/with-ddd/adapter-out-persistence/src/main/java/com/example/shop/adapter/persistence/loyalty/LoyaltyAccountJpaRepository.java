package com.example.shop.adapter.persistence.loyalty;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

interface LoyaltyAccountJpaRepository extends JpaRepository<LoyaltyAccountJpaEntity, String> {

    /** Hai request cùng mở tài khoản cho một khách mới: dòng thứ hai bị bỏ qua, không lỗi. */
    @Modifying
    @Query(
            value = "insert into loyalty.accounts (customer_email) values (:email) "
                    + "on conflict do nothing",
            nativeQuery = true)
    void openIfAbsent(String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from LoyaltyAccountJpaEntity a where a.customerEmail = :email")
    LoyaltyAccountJpaEntity findForUpdate(String email);
}
