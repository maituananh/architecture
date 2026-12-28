package com.example.shop.inventory.application.interactor;

import com.example.shop.application.TransactionRunner;
import com.example.shop.inventory.application.boundary.ManageStockInputBoundary;
import com.example.shop.inventory.application.gateway.StockItemGateway;
import com.example.shop.inventory.application.model.StockOutput;
import com.example.shop.inventory.domain.ProductNotFoundException;
import com.example.shop.inventory.domain.StockItem;
import com.example.shop.sharedkernel.Quantity;
import com.example.shop.sharedkernel.Sku;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ManageStockInteractor implements ManageStockInputBoundary {

    private final StockItemGateway stockItems;
    private final TransactionRunner transaction;

    public ManageStockInteractor(StockItemGateway stockItems, TransactionRunner transaction) {
        this.stockItems = stockItems;
        this.transaction = transaction;
    }

    @Override
    public StockOutput getStock(String sku) {
        return transaction.call(
                () ->
                        stockItems
                                .findBySku(new Sku(sku))
                                .map(StockOutput::from)
                                .orElseThrow(() -> new ProductNotFoundException(sku)));
    }

    @Override
    public List<StockOutput> receive(ReceiveStockInput command) {
        Map<Sku, Quantity> quantityBySku = new LinkedHashMap<>();
        for (ReceiveStockInput.Item item : command.items()) {
            quantityBySku.merge(new Sku(item.sku()), new Quantity(item.quantity()), Quantity::add);
        }
        return transaction.call(
                () -> {
                    List<StockItem> locked =
                            StockLocking.lockAll(stockItems, quantityBySku.keySet());
                    locked.forEach(item -> item.receive(quantityBySku.get(item.sku())));
                    stockItems.saveAll(locked);
                    return locked.stream().map(StockOutput::from).toList();
                });
    }
}
