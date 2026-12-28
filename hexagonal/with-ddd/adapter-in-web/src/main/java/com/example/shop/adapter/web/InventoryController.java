package com.example.shop.adapter.web;

import com.example.shop.adapter.web.dto.ReceiveStockRequest;
import com.example.shop.adapter.web.dto.ReceiveStockResponse;
import com.example.shop.inventory.application.port.in.ManageStockUseCase;
import com.example.shop.inventory.application.port.in.ManageStockUseCase.ReceiveStockCommand;
import com.example.shop.inventory.application.view.StockView;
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

    private final ManageStockUseCase stock;

    public InventoryController(ManageStockUseCase stock) {
        this.stock = stock;
    }

    @GetMapping("/{sku}")
    public StockView getStock(@PathVariable String sku) {
        return stock.getStock(sku);
    }

    @PostMapping("/receipts")
    public ReceiveStockResponse receive(@Valid @RequestBody ReceiveStockRequest request) {
        ReceiveStockCommand command =
                new ReceiveStockCommand(
                        request.items().stream()
                                .map(
                                        item ->
                                                new ReceiveStockCommand.Item(
                                                        item.sku(), item.quantity()))
                                .toList());
        return new ReceiveStockResponse(stock.receive(command));
    }
}
