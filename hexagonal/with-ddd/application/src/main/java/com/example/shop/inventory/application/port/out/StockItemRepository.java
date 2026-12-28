package com.example.shop.inventory.application.port.out;

import com.example.shop.inventory.domain.StockItem;
import com.example.shop.sharedkernel.Sku;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/** Repository của aggregate {@link StockItem} (case D11: mỗi Aggregate Root một repository). */
public interface StockItemRepository {

    Optional<StockItem> findBySku(Sku sku);

    /**
     * Khoá các mặt hàng cho đến hết transaction. SKU không có thì không nằm trong kết quả.
     *
     * <p>Luôn khoá theo thứ tự SKU tăng dần. Nếu đơn 1 khoá A rồi chờ B, trong khi đơn 2 khoá B rồi chờ
     * A, hai bên sẽ chờ nhau mãi.
     */
    List<StockItem> findAllForUpdate(Collection<Sku> skus);

    void add(StockItem item);

    void saveAll(Collection<StockItem> items);
}
