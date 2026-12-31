package com.example.shop.service;

import com.example.shop.dto.CreateProductRequest;
import com.example.shop.dto.PageResponse;
import com.example.shop.dto.ProductResponse;
import com.example.shop.dto.UpdateProductRequest;
import com.example.shop.entity.Product;
import com.example.shop.entity.Stock;
import com.example.shop.error.BusinessException;
import com.example.shop.error.ErrorCode;
import com.example.shop.repository.ProductRepository;
import com.example.shop.repository.StockRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {

    private final ProductRepository products;
    private final StockRepository stocks;

    public ProductService(ProductRepository products, StockRepository stocks) {
        this.products = products;
        this.stocks = stocks;
    }

    @Transactional
    public ProductResponse create(CreateProductRequest request) {
        Product product = new Product(request.sku(), request.name(), request.price());
        try {
            products.save(product);
        } catch (DataIntegrityViolationException e) {
            // Dữ liệu đã validate, nên ở đây chỉ có thể là trùng khoá chính. Để database bắt trùng
            // chắc chắn hơn hỏi "đã có chưa" rồi mới lưu: giữa hai bước đó, một request khác có
            // thể chen vào tạo cùng SKU.
            throw new BusinessException(
                    ErrorCode.PRODUCT_ALREADY_EXISTS, "SKU " + request.sku() + " đã được dùng.");
        }
        stocks.save(new Stock(request.sku()));
        return ProductResponse.from(product);
    }

    @Transactional
    public ProductResponse update(String sku, UpdateProductRequest request) {
        Product product = findProduct(sku);
        if (product.isDiscontinued()) {
            throw new BusinessException(
                    ErrorCode.PRODUCT_DISCONTINUED, "Sản phẩm " + sku + " đã ngừng bán.");
        }
        product.setName(request.name());
        product.setPrice(request.price());
        products.save(product);
        return ProductResponse.from(product);
    }

    /** Xoá mềm: chỉ đánh dấu, vì các đơn cũ vẫn trỏ tới sản phẩm này. */
    @Transactional
    public void discontinue(String sku) {
        Product product = findProduct(sku);
        product.setDiscontinued(true);
        products.save(product);
    }

    @Transactional(readOnly = true)
    public ProductResponse get(String sku) {
        return ProductResponse.from(findProduct(sku));
    }

    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> search(
            String text, boolean includeDiscontinued, int page, int size) {
        return PageResponse.from(
                products.search(escapeLike(text), includeDiscontinued, PageRequest.of(page, size))
                        .map(ProductResponse::from));
    }

    /** Trong LIKE, "%" và "_" là ký tự đại diện. Người dùng gõ chúng thì phải tìm đúng ký tự đó. */
    private static String escapeLike(String text) {
        return text.replace("!", "!!").replace("%", "!%").replace("_", "!_");
    }

    private Product findProduct(String sku) {
        return products.findById(sku)
                .orElseThrow(
                        () ->
                                new BusinessException(
                                        ErrorCode.PRODUCT_NOT_FOUND,
                                        "Không có sản phẩm " + sku + "."));
    }
}
