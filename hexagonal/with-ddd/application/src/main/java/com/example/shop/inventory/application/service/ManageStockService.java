package com.example.shop.inventory.application.service;

import com.example.shop.application.TransactionRunner;
import com.example.shop.inventory.application.port.in.ManageStockUseCase;
import com.example.shop.inventory.application.port.out.StockItemRepository;
import com.example.shop.inventory.application.view.StockView;
import com.example.shop.inventory.domain.ProductNotFoundException;
import com.example.shop.inventory.domain.StockItem;
import com.example.shop.sharedkernel.Quantity;
import com.example.shop.sharedkernel.Sku;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ManageStockService implements ManageStockUseCase {

    private final StockItemRepository stockItems;
    private final TransactionRunner transaction;

    public ManageStockService(StockItemRepository stockItems, TransactionRunner transaction) {
        this.stockItems = stockItems;
        this.transaction = transaction;
    }

    @Override
    public StockView getStock(String sku) {
        return transaction.call(
                () ->
                        stockItems
                                .findBySku(new Sku(sku))
                                .map(StockView::from)
                                .orElseThrow(() -> new ProductNotFoundException(sku)));
    }

    @Override
    public List<StockView> receive(ReceiveStockCommand command) {
        Map<Sku, Quantity> quantityBySku = new LinkedHashMap<>();
        for (ReceiveStockCommand.Item item : command.items()) {
            quantityBySku.merge(new Sku(item.sku()), new Quantity(item.quantity()), Quantity::add);
        }
        return transaction.call(
                () -> {
                    List<StockItem> locked =
                            StockLocking.lockAll(stockItems, quantityBySku.keySet());
                    locked.forEach(item -> item.receive(quantityBySku.get(item.sku())));
                    stockItems.saveAll(locked);
                    return locked.stream().map(StockView::from).toList();
                });
    }
}
