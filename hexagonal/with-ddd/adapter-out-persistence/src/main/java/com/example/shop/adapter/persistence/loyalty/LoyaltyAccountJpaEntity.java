package com.example.shop.adapter.persistence.loyalty;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.Table;
import java.util.HashMap;
import java.util.Map;

@Entity
@Table(schema = "loyalty", name = "accounts")
class LoyaltyAccountJpaEntity {

    @Id String customerEmail;

    @ElementCollection
    @CollectionTable(
            schema = "loyalty",
            name = "points",
            joinColumns = @JoinColumn(name = "customer_email"))
    @MapKeyColumn(name = "order_number")
    @Column(name = "points")
    Map<String, Long> pointsByOrder = new HashMap<>();

    LoyaltyAccountJpaEntity() {}
}
