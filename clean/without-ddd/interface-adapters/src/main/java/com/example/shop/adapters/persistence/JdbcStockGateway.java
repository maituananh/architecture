package com.example.shop.adapters.persistence;

import com.example.shop.entities.Stock;
import com.example.shop.usecases.gateway.StockGateway;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class JdbcStockGateway implements StockGateway {

    private final JdbcClient jdbc;

    JdbcStockGateway(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<Stock> findBySku(String sku) {
        return jdbc.sql("select * from stock where sku = ?")
                .param(sku)
                .query(JdbcStockGateway::toStock)
                .optional();
    }

    /** Luôn khoá theo thứ tự SKU, để hai đơn không bao giờ chờ nhau vòng tròn. */
    @Override
    public List<Stock> findAllForUpdate(Collection<String> skus) {
        return jdbc.sql("select * from stock where sku in (:skus) order by sku for update")
                .param("skus", skus)
                .query(JdbcStockGateway::toStock)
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
