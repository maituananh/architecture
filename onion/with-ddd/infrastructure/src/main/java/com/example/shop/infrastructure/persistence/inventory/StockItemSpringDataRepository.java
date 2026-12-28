package com.example.shop.infrastructure.persistence.inventory;

import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

interface StockItemSpringDataRepository extends JpaRepository<StockItemJpaEntity, String> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from StockItemJpaEntity s where s.sku in :skus order by s.sku")
    List<StockItemJpaEntity> findAllForUpdate(Collection<String> skus);
}
