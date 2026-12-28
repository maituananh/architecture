package com.example.shop.adapters.persistence.ordering;

import com.example.shop.ordering.application.model.OrderSummaryOutput;
import com.example.shop.ordering.domain.OrderStatus;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

interface OrderJpaRepository extends JpaRepository<OrderJpaEntity, String> {

    @Query(value = "select nextval('ordering.order_number_seq')", nativeQuery = true)
    long nextOrderSequence();

    /** Cố ý không đọc kèm các dòng: chúng được đọc bằng câu riêng, sau khi đã giữ khoá. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from OrderJpaEntity o where o.orderNumber = :orderNumber")
    Optional<OrderJpaEntity> findForUpdate(String orderNumber);

    @Query(
            """
            select new com.example.shop.ordering.application.model.OrderSummaryOutput(
                o.orderNumber, o.status, o.total, size(o.lines), o.createdAt)
            from OrderJpaEntity o
            where :status is null or o.status = :status
            order by o.orderNumber desc
            """)
    Page<OrderSummaryOutput> findSummaries(OrderStatus status, Pageable pageable);
}
