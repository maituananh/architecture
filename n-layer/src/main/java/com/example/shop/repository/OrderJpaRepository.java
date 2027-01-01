package com.example.shop.repository;

import com.example.shop.dto.OrderSummaryResponse;
import com.example.shop.entity.Order;
import com.example.shop.entity.OrderStatus;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

/**
 * Đọc và ghi đơn hàng.
 *
 * <p>Class mẫu của khái niệm KHOÁ BI QUAN (chương 3): xem {@link #findForUpdate}.
 */
public interface OrderJpaRepository extends JpaRepository<Order, String> {

    @Query(value = "select nextval('order_number_seq')", nativeQuery = true)
    long nextOrderSequence();

    /**
     * Khoá đơn cho đến hết transaction. Request khác muốn khoá cùng đơn phải chờ.
     *
     * <p>Cố ý KHÔNG đọc kèm các dòng đơn (join fetch). Đọc kèm thì ta có thể nhận các dòng cũ, của
     * lúc còn đang chờ khoá. Phải giữ được khoá rồi mới đọc các dòng, bằng một câu truy vấn riêng.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from Order o where o.orderNumber = :orderNumber")
    Optional<Order> findForUpdate(String orderNumber);

    /** Lấy thẳng các cột cần hiển thị, không tải cả đơn lẫn các dòng của từng đơn. */
    @Query(
            """
            select new com.example.shop.dto.OrderSummaryResponse(
                o.orderNumber, o.status, o.total, size(o.lines), o.createdAt)
            from Order o
            where :status is null or o.status = :status
            order by o.orderNumber desc
            """)
    Page<OrderSummaryResponse> findSummaries(OrderStatus status, Pageable pageable);
}
