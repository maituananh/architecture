package com.example.shop.inventory.domain;

import com.example.shop.sharedkernel.Money;
import com.example.shop.sharedkernel.Sku;

/**
 * Sản phẩm: tên, giá, còn bán hay không.
 *
 * <p>Case D15: phần này CỐ Ý giữ là CRUD đơn giản, không làm aggregate. Ngoài "không sửa sản phẩm đã
 * ngừng bán" thì chẳng có quy tắc nào để giữ; thêm lớp ở đây chỉ tốn công.
 */
public record Product(Sku sku, String name, Money price, boolean discontinued, Long version) {

    public static Product createNew(Sku sku, String name, Money price) {
        return new Product(sku, name, price, false, null);
    }

    public Product withDetails(String newName, Money newPrice) {
        return new Product(sku, newName, newPrice, discontinued, version);
    }

    public Product asDiscontinued() {
        return new Product(sku, name, price, true, version);
    }
}
