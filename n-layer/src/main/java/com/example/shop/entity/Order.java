package com.example.shop.entity;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Đơn hàng.
 *
 * <p>Class này chỉ chứa dữ liệu. Mọi quy tắc (khi nào được sửa, khi nào được xác nhận...) nằm trong
 * OrderService.
 */
public class Order {

    private String orderNumber;

    private OrderStatus status;

    private String customerEmail;

    private ShippingAddress shippingAddress;

    private List<OrderLine> lines = new ArrayList<>();

    private long total;

    private String paymentReference;

    private Instant createdAt;

    /** Repository tăng mỗi lần lưu, để phát hiện hai người sửa cùng lúc. Null là chưa lưu lần nào. */
    private Long version;

    /** Dựng lại đơn đã lưu. Chỉ dành cho repository. */
    public Order(
            String orderNumber,
            OrderStatus status,
            String customerEmail,
            ShippingAddress shippingAddress,
            List<OrderLine> lines,
            long total,
            String paymentReference,
            Instant createdAt,
            long version) {
        this.orderNumber = orderNumber;
        this.status = status;
        this.customerEmail = customerEmail;
        this.shippingAddress = shippingAddress;
        this.lines = lines;
        this.total = total;
        this.paymentReference = paymentReference;
        this.createdAt = createdAt;
        this.version = version;
    }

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

    public void setVersion(long version) {
        this.version = version;
    }
}
