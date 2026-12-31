package com.example.shop.repository;

import com.example.shop.entity.Stock;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class StockRepository {

    private final JdbcClient jdbc;

    public StockRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<Stock> findById(String sku) {
        return jdbc.sql("select * from stock where sku = ?")
                .param(sku)
                .query(StockRepository::toStock)
                .optional();
    }

    /**
     * Khoá các dòng tồn cho đến hết transaction.
     *
     * <p>Luôn khoá theo thứ tự SKU. Nếu đơn 1 khoá A rồi chờ B, trong khi đơn 2 khoá B rồi chờ A,
     * hai bên sẽ chờ nhau mãi (deadlock). Cùng một thứ tự thì không thể xảy ra chuyện đó.
     */
    public List<Stock> findAllForUpdate(Collection<String> skus) {
        return jdbc.sql("select * from stock where sku in (:skus) order by sku for update")
                .param("skus", skus)
                .query(StockRepository::toStock)
                .list();
    }

    public void save(Stock stock) {
        jdbc.sql(
                        """
                        insert into stock (sku, on_hand, reserved) values (?, ?, ?)
                        on conflict (sku) do update
                        set on_hand = excluded.on_hand, reserved = excluded.reserved
                        """)
                .params(stock.getSku(), stock.getOnHand(), stock.getReserved())
                .update();
    }

    private static Stock toStock(ResultSet rs, int row) throws SQLException {
        return new Stock(rs.getString("sku"), rs.getLong("on_hand"), rs.getLong("reserved"));
    }
}
