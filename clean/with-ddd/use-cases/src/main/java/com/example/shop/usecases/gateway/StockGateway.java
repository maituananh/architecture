package com.example.shop.usecases.gateway;

import com.example.shop.entities.Stock;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface StockGateway {

    Optional<Stock> findBySku(String sku);

    /**
     * Khoá các dòng tồn cho đến hết transaction. SKU không có thì không nằm trong kết quả.
     *
     * <p>Luôn khoá theo thứ tự SKU tăng dần. Nếu đơn 1 khoá A rồi chờ B, trong khi đơn 2 khoá B rồi chờ
     * A, hai bên sẽ chờ nhau mãi.
     */
    List<Stock> findAllForUpdate(Collection<String> skus);

    void saveAll(Collection<Stock> stocks);
}
