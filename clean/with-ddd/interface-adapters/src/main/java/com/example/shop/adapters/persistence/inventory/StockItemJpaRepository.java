package com.example.shop.adapters.persistence.inventory;

import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

/**
 * Class mẫu của khái niệm KHOÁ BI QUAN Ở AGGREGATE ROOT (chương 21): khoá dòng của {@code StockItem} rồi mới đọc, để hai
 * đơn mua cùng một món phải lần lượt. Luôn khoá theo thứ tự SKU để chúng không chờ nhau mãi.
 *
 * <p>Bản không DDD khoá y như vậy ở bảng tồn.
 */
interface StockItemJpaRepository extends JpaRepository<StockItemJpaEntity, String> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from StockItemJpaEntity s where s.sku in :skus order by s.sku")
    List<StockItemJpaEntity> findAllForUpdate(Collection<String> skus);
}
