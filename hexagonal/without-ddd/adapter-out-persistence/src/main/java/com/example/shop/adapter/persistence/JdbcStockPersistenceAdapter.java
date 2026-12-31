package com.example.shop.adapter.persistence;

import com.example.shop.application.port.out.StockRepository;
import com.example.shop.domain.Stock;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class JdbcStockPersistenceAdapter implements StockRepository {

    private final JdbcClient jdbc;

    JdbcStockPersistenceAdapter(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<Stock> findBySku(String sku) {
        return jdbc.sql("select * from stock where sku = ?")
                .param(sku)
                .query(JdbcStockPersistenceAdapter::toStock)
                .optional();
    }

    /** Luôn khoá theo thứ tự SKU, để hai đơn không bao giờ chờ nhau vòng tròn. */
    @Override
    public List<Stock> findAllForUpdate(Collection<String> skus) {
        return jdbc.sql("select * from stock where sku in (:skus) order by sku for update")
                .param("skus", skus)
                .query(JdbcStockPersistenceAdapter::toStock)
                .list();
    }

    @Override
    public void saveAll(Collection<Stock> changed) {
        for (Stock stock : changed) {
            jdbc.sql(
                            """
                            insert into stock (sku, on_hand, reserved) values (?, ?, ?)
                            on conflict (sku) do update
                            set on_hand = excluded.on_hand, reserved = excluded.reserved
                            """)
                    .params(stock.getSku(), stock.getOnHand(), stock.getReserved())
                    .update();
        }
    }

    private static Stock toStock(ResultSet rs, int row) throws SQLException {
        return new Stock(rs.getString("sku"), rs.getLong("on_hand"), rs.getLong("reserved"));
    }
}
