package com.example.shop.ordering.domain;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Đơn hàng.
 *
 * <p>Giống n-layer, class này chỉ chứa dữ liệu, quy tắc nằm trong các use case. Khác n-layer ở chỗ
 * không còn annotation nào của JPA: nó không biết mình được lưu ở đâu.
 */
public class Order {

    private final String orderNumber;
    private final String customerEmail;
    private final ShippingAddress shippingAddress;
    private final Instant createdAt;
    private final List<OrderLine> lines;
    private OrderStatus status;
    private long total;
    private String paymentReference;
    private Long version;

    /** Đơn nháp mới, chưa được lưu lần nào. */
    public Order(
            String orderNumber,
            String customerEmail,
            ShippingAddress shippingAddress,
            Instant createdAt) {
        this(
                orderNumber,
                customerEmail,
                shippingAddress,
                createdAt,
                List.of(),
                OrderStatus.DRAFT,
                0,
                null,
                null);
    }

    /** Dựng lại một đơn đã lưu. */
    public Order(
            String orderNumber,
            String customerEmail,
            ShippingAddress shippingAddress,
            Instant createdAt,
            List<OrderLine> lines,
            OrderStatus status,
            long total,
            String paymentReference,
            Long version) {
        this.orderNumber = orderNumber;
        this.customerEmail = customerEmail;
        this.shippingAddress = shippingAddress;
        this.createdAt = createdAt;
        this.lines = new ArrayList<>(lines);
        this.status = status;
        this.total = total;
        this.paymentReference = paymentReference;
        this.version = version;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public ShippingAddress getShippingAddress() {
        return shippingAddress;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public List<OrderLine> getLines() {
        return lines;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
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

    /** Số lần đơn đã được sửa, dùng để phát hiện hai người sửa cùng lúc. Null khi chưa lưu. */
    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }
}
