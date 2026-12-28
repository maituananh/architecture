package com.example.shop.inventory.application.service;

import com.example.shop.inventory.application.port.out.StockItemRepository;
import com.example.shop.inventory.domain.ProductNotFoundException;
import com.example.shop.inventory.domain.StockItem;
import com.example.shop.sharedkernel.Sku;
import java.util.List;
import java.util.Set;

final class StockLocking {

    private StockLocking() {}

    /** Khoá tồn của mọi SKU. Thiếu một SKU thì báo lỗi ngay, trước khi thay đổi bất cứ gì. */
    static List<StockItem> lockAll(StockItemRepository stockItems, Set<Sku> skus) {
        List<StockItem> found = stockItems.findAllForUpdate(skus);
        List<Sku> foundSkus = found.stream().map(StockItem::sku).toList();
        for (Sku sku : skus) {
            if (!foundSkus.contains(sku)) {
                throw new ProductNotFoundException(sku.value());
            }
        }
        return found;
    }
}
