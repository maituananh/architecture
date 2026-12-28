package com.example.shop.infrastructure.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "stock")
class StockJpaEntity {

    @Id String sku;

    long onHand;

    long reserved;

    StockJpaEntity() {}
}
