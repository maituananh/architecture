package com.example.shop.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Một sản phẩm trong đơn. Tên và giá được chép lại lúc thêm, nên không đổi theo sản phẩm.
 *
 * <p>Class mẫu cho PRIMITIVE OBSESSION (chương 16): mã sản phẩm là {@code String}, giá là {@code long}.
 */
@Entity
@Table(name = "order_lines")
public class OrderLine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_number")
    private Order order;

    private String sku;

    private String productName;

    private long unitPrice;

    private int quantity;

    /** Dành cho Hibernate. */
    protected OrderLine() {}

    public OrderLine(Order order, String sku, String productName, long unitPrice, int quantity) {
        this.order = order;
        this.sku = sku;
        this.productName = productName;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    public String getSku() {
        return sku;
    }

    public String getProductName() {
        return productName;
    }

    public long getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
