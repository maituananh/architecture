package com.example.shop.adapter.persistence.ordering;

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

    String promotionCode;

    long discount;

    long total;

    String paymentReference;

    Instant createdAt;

    /** Hibernate tự tăng mỗi lần sửa. Null nghĩa là đơn chưa được lưu lần nào. */
    @Version Long version;

    OrderJpaEntity() {}
}
