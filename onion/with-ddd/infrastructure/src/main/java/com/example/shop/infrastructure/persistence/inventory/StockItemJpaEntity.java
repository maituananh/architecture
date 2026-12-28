package com.example.shop.infrastructure.persistence.inventory;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(schema = "inventory", name = "stock_items")
class StockItemJpaEntity {

    @Id String sku;

    long onHand;

    long reserved;

    StockItemJpaEntity() {}
}
