package com.example.shop.entity;


/** Tồn kho của một sản phẩm. */
public class Stock {

    private String sku;

    /** Số hàng đang thật sự nằm trong kho. */
    private long onHand;

    /** Phần đã hứa cho các đơn đã xác nhận nhưng chưa xuất giao. */
    private long reserved;

    public Stock(String sku) {
        this.sku = sku;
    }

    public Stock(String sku, long onHand, long reserved) {
        this.sku = sku;
        this.onHand = onHand;
        this.reserved = reserved;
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
