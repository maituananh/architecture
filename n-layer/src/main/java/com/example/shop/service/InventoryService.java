package com.example.shop.service;

import com.example.shop.dto.ReceiveStockRequest;
import com.example.shop.dto.ReceiveStockResponse;
import com.example.shop.dto.StockResponse;
import com.example.shop.entity.Stock;
import com.example.shop.error.BusinessException;
import com.example.shop.error.ErrorCode;
import com.example.shop.repository.StockJpaRepository;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Nghiệp vụ tồn kho.
 *
 * <p>Class mẫu của khái niệm PHỤ THUỘC (chương 4): nó cần {@code StockJpaRepository}, và không nhắc tên class nào
 * của đơn hàng. Đơn hàng gọi sang đây, chiều ngược lại thì không.
 */
@Service
public class InventoryService {

    private final StockJpaRepository stocks;

    public InventoryService(StockJpaRepository stocks) {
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
        }
    }

    /** Trả lại phần đã giữ. */
    @Transactional
    public void release(Map<String, Long> quantityBySku) {
        for (Stock stock : lockStocks(quantityBySku)) {
            stock.setReserved(stock.getReserved() - quantityBySku.get(stock.getSku()));
        }
    }

    /** Hàng rời kho: trừ tồn thật, đồng thời thôi giữ. */
    @Transactional
    public void deduct(Map<String, Long> quantityBySku) {
        for (Stock stock : lockStocks(quantityBySku)) {
            long quantity = quantityBySku.get(stock.getSku());
            stock.setOnHand(stock.getOnHand() - quantity);
            stock.setReserved(stock.getReserved() - quantity);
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
