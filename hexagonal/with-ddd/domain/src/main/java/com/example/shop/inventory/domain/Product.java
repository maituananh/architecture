package com.example.shop.inventory.domain;

import com.example.shop.sharedkernel.Money;
import com.example.shop.sharedkernel.Sku;

/**
 * Sản phẩm: tên, giá, còn bán hay không.
 *
 * <p>Case D15: phần này CỐ Ý giữ là CRUD đơn giản, không làm aggregate. Chỉ có một quy tắc là "ngừng
 * bán thì không dùng nữa"; thêm lớp ở đây chỉ tốn công. Vì là dữ liệu CRUD nên nó để record so sánh mọi
 * trường, khác với Entity như {@link StockItem} chỉ so định danh.
 *
 * <p>Bản không DDD: {@code Product} là class có setter, use case tự hỏi {@code isDiscontinued()}.
 */
public record Product(Sku sku, String name, Money price, boolean discontinued, Long version) {

    public static Product createNew(Sku sku, String name, Money price) {
        return new Product(sku, name, price, false, null);
    }

    public Product withDetails(String newName, Money newPrice) {
        return new Product(sku, newName, newPrice, discontinued, version);
    }

    /** Gọi trước khi bán hoặc sửa. Quy tắc nằm ở đây để không use case nào phải tự viết {@code if}. */
    public void ensureAvailable() {
        if (discontinued) {
            throw new ProductDiscontinuedException(sku.value());
        }
    }

    public Product asDiscontinued() {
        return new Product(sku, name, price, true, version);
    }
}
