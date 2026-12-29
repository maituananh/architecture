package com.example.shop.loyalty.application.port.out;

import com.example.shop.loyalty.domain.CustomerId;
import com.example.shop.loyalty.domain.LoyaltyAccount;
import java.util.Optional;

/** Mỗi Aggregate Root một repository. */
public interface LoyaltyAccountRepository {

    Optional<LoyaltyAccount> find(CustomerId customerId);

    /**
     * Lấy tài khoản để sửa, chưa có thì mở mới. Ai sửa cùng tài khoản phải chờ, để quyết định trong
     * aggregate luôn dựa trên dữ liệu mới nhất. Ví dụ tin "đã xác nhận" và "đã huỷ" của một đơn đến cùng
     * lúc: không chờ thì cả hai đều tưởng đơn chưa được ghi.
     */
    LoyaltyAccount lockOrOpen(CustomerId customerId);

    void save(LoyaltyAccount account);
}
