package com.example.shop.application.fake;

import com.example.shop.domain.service.ProductRepository;
import com.example.shop.domain.service.PageResult;
import com.example.shop.domain.model.Product;
import com.example.shop.domain.model.exception.ProductAlreadyExistsException;
import java.util.List;
import java.util.Optional;

public class InMemoryProductRepository extends InMemoryTable<Product> implements ProductRepository {

    @Override
    public Optional<Product> findBySku(String sku) {
        return Optional.ofNullable(rows.get(sku)).map(InMemoryProductRepository::copy);
    }

    @Override
    public PageResult<Product> search(String text, boolean includeDiscontinued, int page, int size) {
        List<Product> found =
                rows.values().stream()
                        .filter(product -> includeDiscontinued || !product.isDiscontinued())
                        .filter(product -> product.getName().contains(text))
                        .toList();
        List<Product> items = found.stream().skip((long) page * size).limit(size).toList();
        return new PageResult<>(items, page, size, found.size());
    }

    @Override
    public void add(Product product) {
        if (rows.containsKey(product.getSku())) {
            throw new ProductAlreadyExistsException(product.getSku());
        }
        rows.put(product.getSku(), copy(product));
    }

    @Override
    public void save(Product product) {
        rows.put(product.getSku(), copy(product));
    }

    private static Product copy(Product product) {
        return new Product(
                product.getSku(),
                product.getName(),
                product.getPrice(),
                product.isDiscontinued(),
                product.getVersion());
    }
}
