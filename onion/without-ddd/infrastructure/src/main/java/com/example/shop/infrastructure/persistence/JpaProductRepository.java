package com.example.shop.infrastructure.persistence;

import com.example.shop.domain.service.ConcurrentModificationException;
import com.example.shop.domain.service.ProductRepository;
import com.example.shop.domain.service.PageResult;
import com.example.shop.domain.model.Product;
import com.example.shop.domain.model.exception.ProductAlreadyExistsException;
import java.util.Objects;
import java.util.Optional;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

@Repository
class JpaProductRepository implements ProductRepository {

    private final ProductSpringDataRepository products;

    JpaProductRepository(ProductSpringDataRepository products) {
        this.products = products;
    }

    @Override
    public Optional<Product> findBySku(String sku) {
        return products.findById(sku).map(JpaProductRepository::toDomain);
    }

    @Override
    public PageResult<Product> search(
            String text, boolean includeDiscontinued, int page, int size) {
        Page<ProductJpaEntity> found =
                products.search(escapeLike(text), includeDiscontinued, PageRequest.of(page, size));
        return new PageResult<>(
                found.getContent().stream().map(JpaProductRepository::toDomain).toList(),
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
            throw new ProductAlreadyExistsException(product.getSku());
        }
    }

    @Override
    public void save(Product product) {
        ProductJpaEntity entity = products.findById(product.getSku()).orElseThrow();
        if (!Objects.equals(entity.version, product.getVersion())) {
            throw new ConcurrentModificationException(
                    "Sản phẩm " + product.getSku() + " đã bị người khác sửa.", null);
        }
        copy(product, entity);
        try {
            products.saveAndFlush(entity);
        } catch (ConcurrencyFailureException e) {
            throw new ConcurrentModificationException(
                    "Sản phẩm " + product.getSku() + " vừa bị người khác sửa.", e);
        }
    }

    private static Product toDomain(ProductJpaEntity entity) {
        return new Product(
                entity.sku, entity.name, entity.price, entity.discontinued, entity.version);
    }

    private static void copy(Product product, ProductJpaEntity entity) {
        entity.sku = product.getSku();
        entity.name = product.getName();
        entity.price = product.getPrice();
        entity.discontinued = product.isDiscontinued();
    }

    /** Trong LIKE, "%" và "_" là ký tự đại diện. Người dùng gõ chúng thì phải tìm đúng ký tự đó. */
    private static String escapeLike(String text) {
        return text.replace("!", "!!").replace("%", "!%").replace("_", "!_");
    }
}
