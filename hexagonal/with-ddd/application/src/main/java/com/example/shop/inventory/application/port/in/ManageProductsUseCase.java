package com.example.shop.inventory.application.port.in;

import com.example.shop.application.PageResult;
import com.example.shop.inventory.application.view.ProductView;

/** Quản lý sản phẩm. Gom vào một interface vì đây là thêm, sửa, xem đơn thuần. */
public interface ManageProductsUseCase {

    ProductView create(CreateProductCommand command);

    ProductView update(UpdateProductCommand command);

    /** Xoá mềm: chỉ đánh dấu, vì các đơn cũ vẫn nhắc tới sản phẩm này. Gọi lại nhiều lần vẫn được. */
    ProductView discontinue(String sku);

    ProductView get(String sku);

    PageResult<ProductView> search(SearchProductsQuery query);

    record CreateProductCommand(String sku, String name, long price) {}

    record UpdateProductCommand(String sku, String name, long price) {}

    /**
     * @param text một phần tên sản phẩm; chuỗi rỗng thì lấy tất cả
     */
    record SearchProductsQuery(String text, boolean includeDiscontinued, int page, int size) {}
}
