package com.example.shop.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Tồn kho của một sản phẩm.
 *
 * <p>Class mẫu cho chỗ chưa ĐÓNG GÓI (chương 4): ai cũng đặt được số tồn và số đã giữ.
 */
@Entity
@Table(name = "stock")
public class Stock {

    @Id private String sku;

    /** Số hàng đang thật sự nằm trong kho. */
    private long onHand;

    /** Phần đã hứa cho các đơn đã xác nhận nhưng chưa xuất giao. */
    private long reserved;

    /** Dành cho Hibernate. */
    protected Stock() {}

    public Stock(String sku) {
        this.sku = sku;
    }

    public String getSku() {
        return sku;
    }

    public long getOnHand() {
        return onHand;
    }

    public void setOnHand(long onHand) {
        this.onHand = onHand;
    }

    public long getReserved() {
        return reserved;
    }

    public void setReserved(long reserved) {
        this.reserved = reserved;
    }
}
