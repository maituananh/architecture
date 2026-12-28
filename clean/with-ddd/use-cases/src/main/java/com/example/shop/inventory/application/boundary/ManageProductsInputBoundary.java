package com.example.shop.inventory.application.boundary;

import com.example.shop.application.PageResult;
import com.example.shop.inventory.application.model.ProductOutput;

/** Quản lý sản phẩm. Gom vào một interface vì đây là thêm, sửa, xem đơn thuần. */
public interface ManageProductsInputBoundary {

    ProductOutput create(CreateProductInput command);

    ProductOutput update(UpdateProductInput command);

    /** Xoá mềm: chỉ đánh dấu, vì các đơn cũ vẫn nhắc tới sản phẩm này. Gọi lại nhiều lần vẫn được. */
    ProductOutput discontinue(String sku);

    ProductOutput get(String sku);

    PageResult<ProductOutput> search(SearchProductsInput query);

    record CreateProductInput(String sku, String name, long price) {}

    record UpdateProductInput(String sku, String name, long price) {}

    /**
     * @param text một phần tên sản phẩm; chuỗi rỗng thì lấy tất cả
     */
    record SearchProductsInput(String text, boolean includeDiscontinued, int page, int size) {}
}
