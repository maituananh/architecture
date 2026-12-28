package com.example.shop.infrastructure.persistence.inventory;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

/**
 * Hình dạng của sản phẩm trong database.
 *
 * <p>Class package-private: ngoài module này không ai cầm được nó, compiler lo việc đó.
 */
@Entity
@Table(schema = "inventory", name = "products")
class ProductJpaEntity {

    @Id String sku;

    String name;

    long price;

    boolean discontinued;

    @Version Long version;

    /** Dành cho Hibernate và mapper. */
    ProductJpaEntity() {}
}
