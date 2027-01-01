package com.example.shop.controller;

import com.example.shop.dto.ReceiveStockRequest;
import com.example.shop.dto.ReceiveStockResponse;
import com.example.shop.dto.StockResponse;
import com.example.shop.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Cửa vào HTTP của tồn kho.
 *
 * <p>Class mẫu của khái niệm INVERSION OF CONTROL (chương 5): ứng dụng không tự gọi hai method dưới đây. Spring đọc
 * annotation rồi gọi khi có request tới.
 */
@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping("/{sku}")
    public StockResponse getStock(@PathVariable String sku) {
        return inventoryService.getStock(sku);
    }

    @PostMapping("/receipts")
    public ReceiveStockResponse receive(@Valid @RequestBody ReceiveStockRequest request) {
        return inventoryService.receive(request);
    }
}
