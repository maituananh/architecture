package com.example.shop.repository;

import com.example.shop.entity.Stock;
import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

/**
 * Đọc và ghi tồn kho.
 *
 * <p>Class mẫu của khái niệm KHOÁ BI QUAN (chương 3): xem {@link #findAllForUpdate}.
 */
public interface StockJpaRepository extends JpaRepository<Stock, String> {

    /**
     * Khoá các dòng tồn cho đến hết transaction.
     *
     * <p>Luôn khoá theo thứ tự SKU. Nếu đơn 1 khoá A rồi chờ B, trong khi đơn 2 khoá B rồi chờ A,
     * hai bên sẽ chờ nhau mãi (deadlock). Cùng một thứ tự thì không thể xảy ra chuyện đó.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Stock s where s.sku in :skus order by s.sku")
    List<Stock> findAllForUpdate(Collection<String> skus);
}
