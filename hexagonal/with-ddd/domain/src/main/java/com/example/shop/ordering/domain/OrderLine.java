package com.example.shop.ordering.domain;

/** Một sản phẩm trong đơn. Tên và giá được chép lại lúc thêm, nên không đổi theo sản phẩm. */
public class OrderLine {

    private final String sku;
    private final String productName;
    private final long unitPrice;
    private int quantity;

    public OrderLine(String sku, String productName, long unitPrice, int quantity) {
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
