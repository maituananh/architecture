package com.example.shop.adapters.persistence.inventory;

import com.example.shop.inventory.application.gateway.StockItemGateway;
import com.example.shop.inventory.domain.StockItem;
import com.example.shop.sharedkernel.Sku;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
class JpaStockItemGateway implements StockItemGateway {

    private final StockItemJpaRepository stockItems;

    JpaStockItemGateway(StockItemJpaRepository stockItems) {
        this.stockItems = stockItems;
    }

    @Override
    public Optional<StockItem> findBySku(Sku sku) {
        return stockItems.findById(sku.value()).map(JpaStockItemGateway::toDomain);
    }

    @Override
    public List<StockItem> findAllForUpdate(Collection<Sku> skus) {
        return stockItems.findAllForUpdate(skus.stream().map(Sku::value).toList()).stream()
                .map(JpaStockItemGateway::toDomain)
                .toList();
    }

    @Override
    public void add(StockItem item) {
        store(item, new StockItemJpaEntity());
    }

    @Override
    public void saveAll(Collection<StockItem> items) {
        items.forEach(
                item -> store(item, stockItems.findById(item.sku().value()).orElseThrow()));
    }

    private void store(StockItem item, StockItemJpaEntity entity) {
        entity.sku = item.sku().value();
        entity.onHand = item.onHand();
        entity.reserved = item.reserved();
        stockItems.save(entity);
    }

    private static StockItem toDomain(StockItemJpaEntity entity) {
        return StockItem.restore(new Sku(entity.sku), entity.onHand, entity.reserved);
    }
}
