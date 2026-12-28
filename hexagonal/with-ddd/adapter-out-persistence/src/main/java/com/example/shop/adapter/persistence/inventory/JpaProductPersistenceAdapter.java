package com.example.shop.adapter.persistence.inventory;

import com.example.shop.sharedkernel.Sku;
import com.example.shop.sharedkernel.Money;
import com.example.shop.application.ConcurrentModificationException;
import com.example.shop.inventory.application.port.out.ProductRepository;
import com.example.shop.application.PageResult;
import com.example.shop.inventory.domain.Product;
import com.example.shop.inventory.domain.ProductAlreadyExistsException;
import java.util.Objects;
import java.util.Optional;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

@Repository
class JpaProductPersistenceAdapter implements ProductRepository {

    private final ProductJpaRepository products;

    JpaProductPersistenceAdapter(ProductJpaRepository products) {
        this.products = products;
    }

    @Override
    public Optional<Product> findBySku(Sku sku) {
        return products.findById(sku.value()).map(JpaProductPersistenceAdapter::toDomain);
    }

    @Override
    public PageResult<Product> search(
            String text, boolean includeDiscontinued, int page, int size) {
        Page<ProductJpaEntity> found =
                products.search(escapeLike(text), includeDiscontinued, PageRequest.of(page, size));
        return new PageResult<>(
                found.getContent().stream().map(JpaProductPersistenceAdapter::toDomain).toList(),
                page,
                size,
                found.getTotalElements());
    }

    @Override
    public void add(Product product) {
        ProductJpaEntity entity = new ProductJpaEntity();
        copy(product, entity);
        try {
            products.saveAndFlush(entity);
        } catch (DataIntegrityViolationException e) {
            // Dữ liệu đã được kiểm tra, nên ở đây chỉ có thể là trùng khoá chính.
            throw new ProductAlreadyExistsException(product.sku().value());
        }
    }

    @Override
    public void save(Product product) {
        ProductJpaEntity entity = products.findById(product.sku().value()).orElseThrow();
        if (!Objects.equals(entity.version, product.version())) {
            throw new ConcurrentModificationException(
                    "Sản phẩm " + product.sku() + " đã bị người khác sửa.", null);
        }
        copy(product, entity);
        try {
            products.saveAndFlush(entity);
        } catch (ConcurrencyFailureException e) {
            throw new ConcurrentModificationException(
                    "Sản phẩm " + product.sku() + " vừa bị người khác sửa.", e);
        }
    }

    private static Product toDomain(ProductJpaEntity entity) {
        return new Product(
                new Sku(entity.sku),
                entity.name,
                new Money(entity.price),
                entity.discontinued,
                entity.version);
    }

    private static void copy(Product product, ProductJpaEntity entity) {
        entity.sku = product.sku().value();
        entity.name = product.name();
        entity.price = product.price().amount();
        entity.discontinued = product.discontinued();
    }

    /** Trong LIKE, "%" và "_" là ký tự đại diện. Người dùng gõ chúng thì phải tìm đúng ký tự đó. */
    private static String escapeLike(String text) {
        return text.replace("!", "!!").replace("%", "!%").replace("_", "!_");
    }
}
