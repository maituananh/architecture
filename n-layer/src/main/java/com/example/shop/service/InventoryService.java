package com.example.shop.service;

import com.example.shop.dto.ReceiveStockRequest;
import com.example.shop.dto.ReceiveStockResponse;
import com.example.shop.dto.StockResponse;
import com.example.shop.entity.Stock;
import com.example.shop.error.BusinessException;
import com.example.shop.error.ErrorCode;
import com.example.shop.repository.StockRepository;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryService {

    private final StockRepository stocks;

    public InventoryService(StockRepository stocks) {
        this.stocks = stocks;
    }

    @Transactional(readOnly = true)
    public StockResponse getStock(String sku) {
        return stocks.findById(sku)
                .map(StockResponse::from)
                .orElseThrow(() -> productNotFound(sku));
    }

    @Transactional
    public ReceiveStockResponse receive(ReceiveStockRequest request) {
        Map<String, Long> quantityBySku = new TreeMap<>();
        for (ReceiveStockRequest.Item item : request.items()) {
            quantityBySku.merge(item.sku(), item.quantity().longValue(), Long::sum);
        }

        List<Stock> lockedStocks = lockStocks(quantityBySku);
        for (Stock stock : lockedStocks) {
            stock.setOnHand(stock.getOnHand() + quantityBySku.get(stock.getSku()));
            stocks.save(stock);
        }
        return new ReceiveStockResponse(lockedStocks.stream().map(StockResponse::from).toList());
    }

    /** Giữ hàng cho cả đơn, hoặc không giữ gì nếu có một sản phẩm không đủ. */
    @Transactional
    public void reserve(Map<String, Long> quantityBySku) {
        List<Stock> lockedStocks = lockStocks(quantityBySku);
        for (Stock stock : lockedStocks) {
            long available = stock.getOnHand() - stock.getReserved();
            long needed = quantityBySku.get(stock.getSku());
            if (needed > available) {
                throw new BusinessException(
                        ErrorCode.INSUFFICIENT_STOCK,
                        "Sản phẩm %s cần %d nhưng chỉ còn %d."
                                .formatted(stock.getSku(), needed, available));
            }
        }
        for (Stock stock : lockedStocks) {
            stock.setReserved(stock.getReserved() + quantityBySku.get(stock.getSku()));
            stocks.save(stock);
        }
    }

    /** Trả lại phần đã giữ. */
    @Transactional
    public void release(Map<String, Long> quantityBySku) {
        for (Stock stock : lockStocks(quantityBySku)) {
            stock.setReserved(stock.getReserved() - quantityBySku.get(stock.getSku()));
            stocks.save(stock);
        }
    }

    /** Hàng rời kho: trừ tồn thật, đồng thời thôi giữ. */
    @Transactional
    public void deduct(Map<String, Long> quantityBySku) {
        for (Stock stock : lockStocks(quantityBySku)) {
            long quantity = quantityBySku.get(stock.getSku());
            stock.setOnHand(stock.getOnHand() - quantity);
            stock.setReserved(stock.getReserved() - quantity);
            stocks.save(stock);
        }
    }

    /** Khoá tồn của mọi SKU. Thiếu một SKU thì báo lỗi ngay, trước khi thay đổi bất cứ gì. */
    private List<Stock> lockStocks(Map<String, Long> quantityBySku) {
        List<Stock> found = stocks.findAllForUpdate(quantityBySku.keySet());
        List<String> foundSkus = found.stream().map(Stock::getSku).toList();
        for (String sku : quantityBySku.keySet()) {
            if (!foundSkus.contains(sku)) {
                throw productNotFound(sku);
            }
        }
        return found;
    }

    private static BusinessException productNotFound(String sku) {
        return new BusinessException(
                ErrorCode.PRODUCT_NOT_FOUND, "Không có sản phẩm " + sku + ".");
    }
}
