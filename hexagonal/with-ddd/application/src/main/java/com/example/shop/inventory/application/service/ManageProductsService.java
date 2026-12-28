package com.example.shop.inventory.application.service;

import com.example.shop.application.PageResult;
import com.example.shop.application.TransactionRunner;
import com.example.shop.inventory.application.port.in.ManageProductsUseCase;
import com.example.shop.inventory.application.port.out.ProductRepository;
import com.example.shop.inventory.application.port.out.StockItemRepository;
import com.example.shop.inventory.application.view.ProductView;
import com.example.shop.inventory.domain.Product;
import com.example.shop.inventory.domain.ProductDiscontinuedException;
import com.example.shop.inventory.domain.ProductNotFoundException;
import com.example.shop.inventory.domain.StockItem;
import com.example.shop.sharedkernel.Money;
import com.example.shop.sharedkernel.Sku;

/** Case D15: CRUD thuần, viết thẳng như bản without-ddd. */
public class ManageProductsService implements ManageProductsUseCase {

    private final ProductRepository products;
    private final StockItemRepository stockItems;
    private final TransactionRunner transaction;

    public ManageProductsService(
            ProductRepository products,
            StockItemRepository stockItems,
            TransactionRunner transaction) {
        this.products = products;
        this.stockItems = stockItems;
        this.transaction = transaction;
    }

    @Override
    public ProductView create(CreateProductCommand command) {
        return transaction.call(
                () -> {
                    Sku sku = new Sku(command.sku());
                    Product product =
                            Product.createNew(sku, command.name(), new Money(command.price()));
                    products.add(product);
                    stockItems.add(StockItem.createEmpty(sku));
                    return ProductView.from(product);
                });
    }

    @Override
    public ProductView update(UpdateProductCommand command) {
        return transaction.call(
                () -> {
                    Product product = find(command.sku());
                    if (product.discontinued()) {
                        throw new ProductDiscontinuedException(command.sku());
                    }
                    Product updated =
                            product.withDetails(command.name(), new Money(command.price()));
                    products.save(updated);
                    return ProductView.from(updated);
                });
    }

    @Override
    public ProductView discontinue(String sku) {
        return transaction.call(
                () -> {
                    Product discontinued = find(sku).asDiscontinued();
                    products.save(discontinued);
                    return ProductView.from(discontinued);
                });
    }

    @Override
    public ProductView get(String sku) {
        return transaction.call(() -> ProductView.from(find(sku)));
    }

    @Override
    public PageResult<ProductView> search(SearchProductsQuery query) {
        return transaction.call(
                () ->
                        products.search(
                                        query.text(),
                                        query.includeDiscontinued(),
                                        query.page(),
                                        query.size())
                                .map(ProductView::from));
    }

    private Product find(String sku) {
        return products.findBySku(new Sku(sku))
                .orElseThrow(() -> new ProductNotFoundException(sku));
    }
}
