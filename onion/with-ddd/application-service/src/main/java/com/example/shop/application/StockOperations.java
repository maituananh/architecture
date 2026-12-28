package com.example.shop.application;

import com.example.shop.domain.service.StockRepository;
import com.example.shop.domain.model.Order;
import com.example.shop.domain.model.OrderLine;
import com.example.shop.domain.model.Stock;
import com.example.shop.domain.model.exception.InsufficientStockException;
import com.example.shop.domain.model.exception.ProductNotFoundException;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Các thao tác trên tồn kho mà nhiều use case cần.
 *
 * <p>Không tự mở transaction: nó luôn chạy bên trong transaction của use case gọi nó.
 */
public class StockOperations {

    private final StockRepository stocks;

    public StockOperations(StockRepository stocks) {
        this.stocks = stocks;
    }

    /** Khoá tồn của mọi SKU. Thiếu một SKU thì báo lỗi ngay, trước khi thay đổi bất cứ gì. */
    public List<Stock> lockAll(Map<String, Long> quantityBySku) {
        List<Stock> found = stocks.findAllForUpdate(quantityBySku.keySet());
        List<String> foundSkus = found.stream().map(Stock::getSku).toList();
        for (String sku : quantityBySku.keySet()) {
            if (!foundSkus.contains(sku)) {
                throw new ProductNotFoundException(sku);
            }
        }
        return found;
    }

    /** Giữ hàng cho cả đơn, hoặc không giữ gì nếu có một sản phẩm không đủ. */
    public void reserve(Order order) {
        Map<String, Long> quantityBySku = quantityBySku(order);
        List<Stock> locked = lockAll(quantityBySku);
        for (Stock stock : locked) {
            long available = stock.getOnHand() - stock.getReserved();
            long needed = quantityBySku.get(stock.getSku());
            if (needed > available) {
                throw new InsufficientStockException(stock.getSku(), needed, available);
            }
        }
        for (Stock stock : locked) {
            stock.setReserved(stock.getReserved() + quantityBySku.get(stock.getSku()));
        }
        stocks.saveAll(locked);
    }

    /** Trả lại phần đã giữ cho đơn. */
    public void release(Order order) {
        Map<String, Long> quantityBySku = quantityBySku(order);
        List<Stock> locked = lockAll(quantityBySku);
        for (Stock stock : locked) {
            stock.setReserved(stock.getReserved() - quantityBySku.get(stock.getSku()));
        }
        stocks.saveAll(locked);
    }

    /** Hàng rời kho: trừ tồn thật, đồng thời thôi giữ. */
    public void deduct(Order order) {
        Map<String, Long> quantityBySku = quantityBySku(order);
        List<Stock> locked = lockAll(quantityBySku);
        for (Stock stock : locked) {
            long quantity = quantityBySku.get(stock.getSku());
            stock.setOnHand(stock.getOnHand() - quantity);
            stock.setReserved(stock.getReserved() - quantity);
        }
        stocks.saveAll(locked);
    }

    private static Map<String, Long> quantityBySku(Order order) {
        Map<String, Long> quantityBySku = new TreeMap<>();
        for (OrderLine line : order.getLines()) {
            quantityBySku.put(line.getSku(), (long) line.getQuantity());
        }
        return quantityBySku;
    }
}
