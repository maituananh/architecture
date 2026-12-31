package com.example.shop.entity;


public class Product {

    private String sku;

    private String name;

    private long price;

    private boolean discontinued;

    /** Repository tăng mỗi lần lưu, để phát hiện hai người sửa cùng lúc. Null là chưa lưu lần nào. */
    private Long version;

    public Product(String sku, String name, long price) {
        this.sku = sku;
        this.name = name;
        this.price = price;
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

    public Long getVersion() {
        return version;
    }

    public void setVersion(long version) {
        this.version = version;
    }
}
