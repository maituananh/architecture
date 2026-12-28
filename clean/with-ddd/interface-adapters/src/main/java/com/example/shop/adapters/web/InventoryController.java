package com.example.shop.adapters.web;

import com.example.shop.adapters.web.dto.ReceiveStockRequest;
import com.example.shop.adapters.web.dto.ReceiveStockResponse;
import com.example.shop.inventory.application.boundary.ManageStockInputBoundary;
import com.example.shop.inventory.application.boundary.ManageStockInputBoundary.ReceiveStockInput;
import com.example.shop.inventory.application.model.StockOutput;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final ManageStockInputBoundary stock;

    public InventoryController(ManageStockInputBoundary stock) {
        this.stock = stock;
    }

    @GetMapping("/{sku}")
    public StockOutput getStock(@PathVariable String sku) {
        return stock.getStock(sku);
    }

    @PostMapping("/receipts")
    public ReceiveStockResponse receive(@Valid @RequestBody ReceiveStockRequest request) {
        ReceiveStockInput command =
                new ReceiveStockInput(
                        request.items().stream()
                                .map(
                                        item ->
                                                new ReceiveStockInput.Item(
                                                        item.sku(), item.quantity()))
                                .toList());
        return new ReceiveStockResponse(stock.receive(command));
    }
}
