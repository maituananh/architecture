package com.example.shop.domain.model;

public class Product {

    private final String sku;
    private String name;
    private long price;
    private boolean discontinued;
    private final Long version;

    /** Sản phẩm mới, chưa được lưu lần nào. */
    public Product(String sku, String name, long price) {
        this(sku, name, price, false, null);
    }

    /** Dựng lại một sản phẩm đã lưu. */
    public Product(String sku, String name, long price, boolean discontinued, Long version) {
        this.sku = sku;
        this.name = name;
        this.price = price;
        this.discontinued = discontinued;
        this.version = version;
    }

    public String getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public long getPrice() {
        return price;
    }

    public void setPrice(long price) {
        this.price = price;
    }

    public boolean isDiscontinued() {
        return discontinued;
    }

    public void setDiscontinued(boolean discontinued) {
        this.discontinued = discontinued;
    }

    /** Số lần sản phẩm đã được sửa, dùng để phát hiện hai người sửa cùng lúc. */
    public Long getVersion() {
        return version;
    }
}
