package com.example.shop.adapters.persistence;

import com.example.shop.usecases.gateway.StockGateway;
import com.example.shop.entities.Stock;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
class JpaStockGateway implements StockGateway {

    private final StockJpaRepository stocks;

    JpaStockGateway(StockJpaRepository stocks) {
        this.stocks = stocks;
    }

    @Override
    public Optional<Stock> findBySku(String sku) {
        return stocks.findById(sku).map(JpaStockGateway::toDomain);
    }

    @Override
    public List<Stock> findAllForUpdate(Collection<String> skus) {
        return stocks.findAllForUpdate(skus).stream()
                .map(JpaStockGateway::toDomain)
                .toList();
    }

    @Override
    public void saveAll(Collection<Stock> changed) {
        for (Stock stock : changed) {
            StockJpaEntity entity = stocks.findById(stock.getSku()).orElseGet(StockJpaEntity::new);
            entity.sku = stock.getSku();
            entity.onHand = stock.getOnHand();
            entity.reserved = stock.getReserved();
            stocks.save(entity);
        }
    }

    private static Stock toDomain(StockJpaEntity entity) {
        return new Stock(entity.sku, entity.onHand, entity.reserved);
    }
}
