package com.example.shop.application.fake;

import com.example.shop.application.port.out.StockRepository;
import com.example.shop.domain.Stock;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public class InMemoryStockRepository extends InMemoryTable<Stock> implements StockRepository {

    @Override
    public Optional<Stock> findBySku(String sku) {
        return Optional.ofNullable(rows.get(sku)).map(InMemoryStockRepository::copy);
    }

    @Override
    public List<Stock> findAllForUpdate(Collection<String> skus) {
        return skus.stream().sorted().map(this::findBySku).flatMap(Optional::stream).toList();
    }

    @Override
    public void saveAll(Collection<Stock> stocks) {
        stocks.forEach(stock -> rows.put(stock.getSku(), copy(stock)));
    }

    private static Stock copy(Stock stock) {
        return new Stock(stock.getSku(), stock.getOnHand(), stock.getReserved());
    }
}
