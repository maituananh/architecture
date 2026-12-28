package com.example.shop.inventory.application.interactor;

import com.example.shop.inventory.api.InventoryApi;
import com.example.shop.inventory.api.SellableProduct;
import com.example.shop.inventory.api.StockRequest;
import com.example.shop.inventory.application.gateway.ProductGateway;
import com.example.shop.inventory.application.gateway.StockItemGateway;
import com.example.shop.inventory.domain.Product;
import com.example.shop.inventory.domain.ProductDiscontinuedException;
import com.example.shop.inventory.domain.ProductNotFoundException;
import com.example.shop.inventory.domain.StockItem;
import com.example.shop.sharedkernel.Quantity;
import com.example.shop.sharedkernel.Sku;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.BiConsumer;

/**
 * Hiện thực {@link InventoryApi}. Chỉ điều phối: lấy aggregate, bảo nó làm, lưu lại. Quy tắc nằm trong
 * {@link StockItem}.
 */
public class InventoryService implements InventoryApi {

    private final ProductGateway products;
    private final StockItemGateway stockItems;

    public InventoryService(ProductGateway products, StockItemGateway stockItems) {
        this.products = products;
        this.stockItems = stockItems;
    }

    @Override
    public SellableProduct getSellableProduct(Sku sku) {
        Product product =
                products.findBySku(sku)
                        .orElseThrow(() -> new ProductNotFoundException(sku.value()));
        if (product.discontinued()) {
            throw new ProductDiscontinuedException(sku.value());
        }
        return new SellableProduct(product.sku(), product.name(), product.price());
    }

    @Override
    public void reserve(List<StockRequest> requests) {
        apply(requests, StockItem::reserve);
    }

    @Override
    public void release(List<StockRequest> requests) {
        apply(requests, StockItem::release);
    }

    @Override
    public void deduct(List<StockRequest> requests) {
        apply(requests, StockItem::deduct);
    }

    private void apply(List<StockRequest> requests, BiConsumer<StockItem, Quantity> action) {
        Map<Sku, Quantity> quantityBySku = new TreeMap<>((a, b) -> a.value().compareTo(b.value()));
        requests.forEach(
                request -> quantityBySku.merge(request.sku(), request.quantity(), Quantity::add));
        List<StockItem> locked = StockLocking.lockAll(stockItems, quantityBySku.keySet());
        // Một mặt hàng không đủ thì exception bay ra trước khi có gì được lưu.
        locked.forEach(item -> action.accept(item, quantityBySku.get(item.sku())));
        stockItems.saveAll(locked);
    }
}
