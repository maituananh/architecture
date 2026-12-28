package com.example.shop.application.service;

import com.example.shop.application.port.in.ManageStockUseCase;
import com.example.shop.application.port.out.StockRepository;
import com.example.shop.application.port.out.TransactionRunner;
import com.example.shop.application.view.StockView;
import com.example.shop.domain.Stock;
import com.example.shop.domain.exception.ProductNotFoundException;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class ManageStockService implements ManageStockUseCase {

    private final StockRepository stocks;
    private final StockOperations operations;
    private final TransactionRunner transaction;

    public ManageStockService(
            StockRepository stocks, StockOperations operations, TransactionRunner transaction) {
        this.stocks = stocks;
        this.operations = operations;
        this.transaction = transaction;
    }

    @Override
    public StockView getStock(String sku) {
        return transaction.call(
                () ->
                        stocks.findBySku(sku)
                                .map(StockView::from)
                                .orElseThrow(() -> new ProductNotFoundException(sku)));
    }

    @Override
    public List<StockView> receive(ReceiveStockCommand command) {
        Map<String, Long> quantityBySku = new TreeMap<>();
        for (ReceiveStockCommand.Item item : command.items()) {
            quantityBySku.merge(item.sku(), (long) item.quantity(), Long::sum);
        }
        return transaction.call(
                () -> {
                    List<Stock> locked = operations.lockAll(quantityBySku);
                    for (Stock stock : locked) {
                        stock.setOnHand(stock.getOnHand() + quantityBySku.get(stock.getSku()));
                    }
                    stocks.saveAll(locked);
                    return locked.stream().map(StockView::from).toList();
                });
    }
}
