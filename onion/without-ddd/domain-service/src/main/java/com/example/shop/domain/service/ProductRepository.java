package com.example.shop.domain.service;

import com.example.shop.domain.model.Product;
import java.util.Optional;

public interface ProductRepository {

    Optional<Product> findBySku(String sku);

    /** Tìm theo một phần tên, không phân biệt hoa thường. Xếp theo SKU. */
    PageResult<Product> search(String text, boolean includeDiscontinued, int page, int size);

    /**
     * Thêm sản phẩm mới.
     *
     * @throws com.example.shop.domain.model.exception.ProductAlreadyExistsException nếu SKU đã được dùng
     */
    void add(Product product);

    /**
     * Lưu thay đổi của sản phẩm đã có.
     *
     * @throws ConcurrentModificationException nếu sản phẩm đã bị người khác sửa kể từ lúc đọc
     */
    void save(Product product);
}
