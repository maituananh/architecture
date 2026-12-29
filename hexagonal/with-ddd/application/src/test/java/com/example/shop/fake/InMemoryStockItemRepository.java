package com.example.shop.fake;

import com.example.shop.inventory.application.port.out.StockItemRepository;
import com.example.shop.inventory.domain.StockItem;
import com.example.shop.sharedkernel.Sku;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

class InMemoryStockItemRepository extends InMemoryTable<StockItem> implements StockItemRepository {

    @Override
    public Optional<StockItem> findBySku(Sku sku) {
        return Optional.ofNullable(rows.get(sku.value())).map(InMemoryStockItemRepository::copy);
    }

    @Override
    public List<StockItem> findAllForUpdate(Collection<Sku> skus) {
        return skus.stream().map(this::findBySku).flatMap(Optional::stream).toList();
    }

    @Override
    public void add(StockItem item) {
        rows.put(item.sku().value(), copy(item));
    }

    @Override
    public void saveAll(Collection<StockItem> items) {
        items.forEach(this::add);
    }

    private static StockItem copy(StockItem item) {
        return StockItem.restore(item.sku(), item.onHand(), item.reserved());
    }
}
