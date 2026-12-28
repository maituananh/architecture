package com.example.shop.usecases.interactor;

import com.example.shop.usecases.boundary.ManageStockInputBoundary;
import com.example.shop.usecases.gateway.StockGateway;
import com.example.shop.usecases.gateway.TransactionRunner;
import com.example.shop.usecases.model.StockOutput;
import com.example.shop.entities.Stock;
import com.example.shop.entities.exception.ProductNotFoundException;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class ManageStockInteractor implements ManageStockInputBoundary {

    private final StockGateway stocks;
    private final StockOperations operations;
    private final TransactionRunner transaction;

    public ManageStockInteractor(
            StockGateway stocks, StockOperations operations, TransactionRunner transaction) {
        this.stocks = stocks;
        this.operations = operations;
        this.transaction = transaction;
    }

    @Override
    public StockOutput getStock(String sku) {
        return transaction.call(
                () ->
                        stocks.findBySku(sku)
                                .map(StockOutput::from)
                                .orElseThrow(() -> new ProductNotFoundException(sku)));
    }

    @Override
    public List<StockOutput> receive(ReceiveStockInput command) {
        Map<String, Long> quantityBySku = new TreeMap<>();
        for (ReceiveStockInput.Item item : command.items()) {
            quantityBySku.merge(item.sku(), (long) item.quantity(), Long::sum);
        }
        return transaction.call(
                () -> {
                    List<Stock> locked = operations.lockAll(quantityBySku);
                    for (Stock stock : locked) {
                        stock.setOnHand(stock.getOnHand() + quantityBySku.get(stock.getSku()));
                    }
                    stocks.saveAll(locked);
                    return locked.stream().map(StockOutput::from).toList();
                });
    }
}
