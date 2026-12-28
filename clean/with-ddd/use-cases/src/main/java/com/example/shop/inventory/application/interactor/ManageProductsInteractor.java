package com.example.shop.inventory.application.interactor;

import com.example.shop.application.PageResult;
import com.example.shop.application.TransactionRunner;
import com.example.shop.inventory.application.boundary.ManageProductsInputBoundary;
import com.example.shop.inventory.application.gateway.ProductGateway;
import com.example.shop.inventory.application.gateway.StockItemGateway;
import com.example.shop.inventory.application.model.ProductOutput;
import com.example.shop.inventory.domain.Product;
import com.example.shop.inventory.domain.ProductDiscontinuedException;
import com.example.shop.inventory.domain.ProductNotFoundException;
import com.example.shop.inventory.domain.StockItem;
import com.example.shop.sharedkernel.Money;
import com.example.shop.sharedkernel.Sku;

/** Case D15: CRUD thuần, viết thẳng như bản without-ddd. */
public class ManageProductsInteractor implements ManageProductsInputBoundary {

    private final ProductGateway products;
    private final StockItemGateway stockItems;
    private final TransactionRunner transaction;

    public ManageProductsInteractor(
            ProductGateway products,
            StockItemGateway stockItems,
            TransactionRunner transaction) {
        this.products = products;
        this.stockItems = stockItems;
        this.transaction = transaction;
    }

    @Override
    public ProductOutput create(CreateProductInput command) {
        return transaction.call(
                () -> {
                    Sku sku = new Sku(command.sku());
                    Product product =
                            Product.createNew(sku, command.name(), new Money(command.price()));
                    products.add(product);
                    stockItems.add(StockItem.createEmpty(sku));
                    return ProductOutput.from(product);
                });
    }

    @Override
    public ProductOutput update(UpdateProductInput command) {
        return transaction.call(
                () -> {
                    Product product = find(command.sku());
                    if (product.discontinued()) {
                        throw new ProductDiscontinuedException(command.sku());
                    }
                    Product updated =
                            product.withDetails(command.name(), new Money(command.price()));
                    products.save(updated);
                    return ProductOutput.from(updated);
                });
    }

    @Override
    public ProductOutput discontinue(String sku) {
        return transaction.call(
                () -> {
                    Product discontinued = find(sku).asDiscontinued();
                    products.save(discontinued);
                    return ProductOutput.from(discontinued);
                });
    }

    @Override
    public ProductOutput get(String sku) {
        return transaction.call(() -> ProductOutput.from(find(sku)));
    }

    @Override
    public PageResult<ProductOutput> search(SearchProductsInput query) {
        return transaction.call(
                () ->
                        products.search(
                                        query.text(),
                                        query.includeDiscontinued(),
                                        query.page(),
                                        query.size())
                                .map(ProductOutput::from));
    }

    private Product find(String sku) {
        return products.findBySku(new Sku(sku))
                .orElseThrow(() -> new ProductNotFoundException(sku));
    }
}
