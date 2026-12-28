package com.example.shop.usecases.interactor;

import com.example.shop.usecases.boundary.ManageProductsInputBoundary;
import com.example.shop.usecases.gateway.ProductGateway;
import com.example.shop.usecases.gateway.StockGateway;
import com.example.shop.usecases.gateway.TransactionRunner;
import com.example.shop.usecases.model.PageResult;
import com.example.shop.usecases.model.ProductOutput;
import com.example.shop.entities.Product;
import com.example.shop.entities.Stock;
import com.example.shop.entities.exception.ProductDiscontinuedException;
import com.example.shop.entities.exception.ProductNotFoundException;
import java.util.List;

public class ManageProductsInteractor implements ManageProductsInputBoundary {

    private final ProductGateway products;
    private final StockGateway stocks;
    private final TransactionRunner transaction;

    public ManageProductsInteractor(
            ProductGateway products, StockGateway stocks, TransactionRunner transaction) {
        this.products = products;
        this.stocks = stocks;
        this.transaction = transaction;
    }

    @Override
    public ProductOutput create(CreateProductInput command) {
        return transaction.call(
                () -> {
                    Product product =
                            new Product(command.sku(), command.name(), command.price());
                    products.add(product);
                    stocks.saveAll(List.of(new Stock(command.sku(), 0, 0)));
                    return ProductOutput.from(product);
                });
    }

    @Override
    public ProductOutput update(UpdateProductInput command) {
        return transaction.call(
                () -> {
                    Product product = find(command.sku());
                    if (product.isDiscontinued()) {
                        throw new ProductDiscontinuedException(command.sku());
                    }
                    product.setName(command.name());
                    product.setPrice(command.price());
                    products.save(product);
                    return ProductOutput.from(product);
                });
    }

    @Override
    public ProductOutput discontinue(String sku) {
        return transaction.call(
                () -> {
                    Product product = find(sku);
                    product.setDiscontinued(true);
                    products.save(product);
                    return ProductOutput.from(product);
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
        return products.findBySku(sku).orElseThrow(() -> new ProductNotFoundException(sku));
    }
}
