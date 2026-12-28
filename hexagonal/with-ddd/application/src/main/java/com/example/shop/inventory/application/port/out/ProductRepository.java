package com.example.shop.inventory.application.port.out;

import com.example.shop.application.PageResult;
import com.example.shop.inventory.domain.Product;
import com.example.shop.sharedkernel.Sku;
import java.util.Optional;

public interface ProductRepository {

    Optional<Product> findBySku(Sku sku);

    /** Tìm theo một phần tên, không phân biệt hoa thường. Xếp theo SKU. */
    PageResult<Product> search(String text, boolean includeDiscontinued, int page, int size);

    /**
     * Thêm sản phẩm mới.
     *
     * @throws com.example.shop.inventory.domain.ProductAlreadyExistsException nếu SKU đã được dùng
     */
    void add(Product product);

    /**
     * Lưu thay đổi của sản phẩm đã có.
     *
     * @throws com.example.shop.application.ConcurrentModificationException nếu sản phẩm đã bị người
     *     khác sửa kể từ lúc đọc
     */
    void save(Product product);
}
