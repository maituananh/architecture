package com.example.shop.fake;

import com.example.shop.application.PageResult;
import com.example.shop.inventory.application.port.out.ProductRepository;
import com.example.shop.inventory.domain.Product;
import com.example.shop.inventory.domain.ProductAlreadyExistsException;
import com.example.shop.sharedkernel.Sku;
import java.util.List;
import java.util.Optional;

class InMemoryProductRepository extends InMemoryTable<Product> implements ProductRepository {

    @Override
    public Optional<Product> findBySku(Sku sku) {
        return Optional.ofNullable(rows.get(sku.value()));
    }

    @Override
    public PageResult<Product> search(String text, boolean includeDiscontinued, int page, int size) {
        List<Product> found =
                rows.values().stream()
                        .filter(product -> includeDiscontinued || !product.discontinued())
                        .filter(product -> product.name().contains(text))
                        .toList();
        List<Product> items = found.stream().skip((long) page * size).limit(size).toList();
        return new PageResult<>(items, page, size, found.size());
    }

    @Override
    public void add(Product product) {
        if (rows.containsKey(product.sku().value())) {
            throw new ProductAlreadyExistsException(product.sku().value());
        }
        save(product);
    }

    @Override
    public void save(Product product) {
        rows.put(product.sku().value(), product);
    }
}
