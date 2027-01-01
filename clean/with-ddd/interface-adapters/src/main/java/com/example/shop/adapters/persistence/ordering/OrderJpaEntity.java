package com.example.shop.adapters.persistence.ordering;

import com.example.shop.ordering.domain.OrderStatus;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Một đơn hàng, theo hình dạng của bảng.
 *
 * <p>Class mẫu của khái niệm KHOÁ LẠC QUAN Ở AGGREGATE ROOT (chương 21): một cột version cho cả đơn lẫn các dòng, vì
 * sửa một dòng cũng là sửa đơn. Chỗ tự tăng version khi chỉ các dòng đổi ở {@code JpaOrderGateway}.
 *
 * <p>Bản không DDD cũng có cột version này.
 */
@Entity
@Table(schema = "ordering", name = "orders")
class OrderJpaEntity {

    @Id String orderNumber;

    @Enumerated(EnumType.STRING)
    OrderStatus status;

    String customerEmail;

    @Embedded ShippingAddressJpaEmbeddable shippingAddress;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    List<OrderLineJpaEntity> lines = new ArrayList<>();

    long total;

    String paymentReference;

    Instant createdAt;

    /** Hibernate tự tăng mỗi lần sửa. Null nghĩa là đơn chưa được lưu lần nào. */
    @Version Long version;

    OrderJpaEntity() {}
}
