package com.example.shop.adapter.web;

import com.example.shop.adapter.web.dto.CreateProductRequest;
import com.example.shop.adapter.web.dto.PageResponse;
import com.example.shop.adapter.web.dto.UpdateProductRequest;
import com.example.shop.inventory.application.port.in.ManageProductsUseCase;
import com.example.shop.inventory.application.port.in.ManageProductsUseCase.CreateProductCommand;
import com.example.shop.inventory.application.port.in.ManageProductsUseCase.SearchProductsQuery;
import com.example.shop.inventory.application.port.in.ManageProductsUseCase.UpdateProductCommand;
import com.example.shop.inventory.application.view.ProductView;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.net.URI;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Controller chỉ biết port in. Nó không biết class nào hiện thực, cũng không biết có database. */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ManageProductsUseCase products;

    public ProductController(ManageProductsUseCase products) {
        this.products = products;
    }

    @PostMapping
    public ResponseEntity<ProductView> create(@Valid @RequestBody CreateProductRequest request) {
        ProductView product =
                products.create(
                        new CreateProductCommand(
                                request.sku(), request.name(), request.price()));
        return ResponseEntity.created(URI.create("/api/products/" + product.sku())).body(product);
    }

    @GetMapping
    public PageResponse<ProductView> search(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "false") boolean includeDiscontinued,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return PageResponse.from(
                products.search(new SearchProductsQuery(q, includeDiscontinued, page, size)));
    }

    @GetMapping("/{sku}")
    public ProductView get(@PathVariable String sku) {
        return products.get(sku);
    }

    @PutMapping("/{sku}")
    public ProductView update(
            @PathVariable String sku, @Valid @RequestBody UpdateProductRequest request) {
        return products.update(new UpdateProductCommand(sku, request.name(), request.price()));
    }

    @DeleteMapping("/{sku}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void discontinue(@PathVariable String sku) {
        products.discontinue(sku);
    }
}
