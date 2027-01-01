package com.example.shop.entity;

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
import java.util.Map;
import java.util.TreeMap;

/**
 * Đơn hàng.
 *
 * <p>Class này chỉ chứa dữ liệu. Mọi quy tắc (khi nào được sửa, khi nào được xác nhận...) nằm trong
 * OrderService.
 */
@Entity
@Table(name = "orders")
public class Order {

    @Id private String orderNumber;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    private String customerEmail;

    @Embedded private ShippingAddress shippingAddress;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<OrderLine> lines = new ArrayList<>();

    private long total;

    private String paymentReference;

    private Instant createdAt;

    /** Hibernate tự tăng mỗi lần sửa, để phát hiện hai người sửa cùng lúc. */
    @Version private Long version;

    /** Dành cho Hibernate. */
    protected Order() {}

    public Order(
            String orderNumber,
            String customerEmail,
            ShippingAddress shippingAddress,
            Instant createdAt) {
        this.orderNumber = orderNumber;
        this.status = OrderStatus.DRAFT;
        this.customerEmail = customerEmail;
        this.shippingAddress = shippingAddress;
        this.createdAt = createdAt;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public ShippingAddress getShippingAddress() {
        return shippingAddress;
    }

    public List<OrderLine> getLines() {
        return lines;
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public String getPaymentReference() {
        return paymentReference;
    }

    public void setPaymentReference(String paymentReference) {
        this.paymentReference = paymentReference;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Long getVersion() {
        return version;
    }

    /** Số lượng theo SKU, thứ tự cố định để khoá tồn kho không giẫm nhau. */
    public Map<String, Long> quantityBySku() {
        Map<String, Long> quantityBySku = new TreeMap<>();
        for (OrderLine line : lines) {
            quantityBySku.put(line.getSku(), (long) line.getQuantity());
        }
        return quantityBySku;
    }
}
