package com.example.shop.application.service;

import com.example.shop.application.port.in.ManageProductsUseCase;
import com.example.shop.application.port.out.ProductRepository;
import com.example.shop.application.port.out.StockRepository;
import com.example.shop.application.port.out.TransactionRunner;
import com.example.shop.application.view.PageResult;
import com.example.shop.application.view.ProductView;
import com.example.shop.domain.Product;
import com.example.shop.domain.Stock;
import com.example.shop.domain.exception.ProductDiscontinuedException;
import com.example.shop.domain.exception.ProductNotFoundException;
import java.util.List;

public class ManageProductsService implements ManageProductsUseCase {

    private final ProductRepository products;
    private final StockRepository stocks;
    private final TransactionRunner transaction;

    public ManageProductsService(
            ProductRepository products, StockRepository stocks, TransactionRunner transaction) {
        this.products = products;
        this.stocks = stocks;
        this.transaction = transaction;
    }

    @Override
    public ProductView create(CreateProductCommand command) {
        return transaction.call(
                () -> {
                    Product product =
                            new Product(command.sku(), command.name(), command.price());
                    products.add(product);
                    stocks.saveAll(List.of(new Stock(command.sku(), 0, 0)));
                    return ProductView.from(product);
                });
    }

    @Override
    public ProductView update(UpdateProductCommand command) {
        return transaction.call(
                () -> {
                    Product product = find(command.sku());
                    if (product.isDiscontinued()) {
                        throw new ProductDiscontinuedException(command.sku());
                    }
                    product.setName(command.name());
                    product.setPrice(command.price());
                    products.save(product);
                    return ProductView.from(product);
                });
    }

    @Override
    public ProductView discontinue(String sku) {
        return transaction.call(
                () -> {
                    Product product = find(sku);
                    product.setDiscontinued(true);
                    products.save(product);
                    return ProductView.from(product);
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
        return products.findBySku(sku).orElseThrow(() -> new ProductNotFoundException(sku));
    }
}
