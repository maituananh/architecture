package com.example.shop.adapter.persistence;

import com.example.shop.application.port.out.ConcurrentModificationException;
import com.example.shop.application.port.out.ProductRepository;
import com.example.shop.application.view.PageResult;
import com.example.shop.domain.Product;
import com.example.shop.domain.exception.ProductAlreadyExistsException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class JdbcProductPersistenceAdapter implements ProductRepository {

    private final JdbcClient jdbc;

    JdbcProductPersistenceAdapter(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<Product> findBySku(String sku) {
        return jdbc.sql("select * from products where sku = ?")
                .param(sku)
                .query(JdbcProductPersistenceAdapter::toProduct)
                .optional();
    }

    @Override
    public PageResult<Product> search(
            String text, boolean includeDiscontinued, int page, int size) {
        String where =
                """
                 where lower(name) like lower('%' || :text || '%') escape '!'
                   and (discontinued = false or :all)
                """;
        List<Product> items =
                jdbc.sql("select * from products" + where + " order by sku limit :size offset :offset")
                        .param("text", escapeLike(text))
                        .param("all", includeDiscontinued)
                        .param("size", size)
                        .param("offset", (long) page * size)
                        .query(JdbcProductPersistenceAdapter::toProduct)
                        .list();
        long total =
                jdbc.sql("select count(*) from products" + where)
                        .param("text", escapeLike(text))
                        .param("all", includeDiscontinued)
                        .query(Long.class)
                        .single();
        return new PageResult<>(items, page, size, total);
    }

    @Override
    public void add(Product product) {
        try {
            jdbc.sql(
                            """
                            insert into products (sku, name, price, discontinued, version)
                            values (?, ?, ?, ?, 0)
                            """)
                    .params(
                            product.getSku(),
                            product.getName(),
                            product.getPrice(),
                            product.isDiscontinued())
                    .update();
        } catch (DataIntegrityViolationException e) {
            // Dữ liệu đã được kiểm tra, nên ở đây chỉ có thể là trùng khoá chính.
            throw new ProductAlreadyExistsException(product.getSku());
        }
    }

    @Override
    public void save(Product product) {
        int updated;
        try {
            updated =
                    jdbc.sql(
                                    """
                                    update products set name = ?, price = ?, discontinued = ?,
                                        version = version + 1
                                    where sku = ? and version = ?
                                    """)
                            .params(
                                    product.getName(),
                                    product.getPrice(),
                                    product.isDiscontinued(),
                                    product.getSku(),
                                    product.getVersion())
                            .update();
        } catch (ConcurrencyFailureException e) {
            throw new ConcurrentModificationException(
                    "Sản phẩm " + product.getSku() + " vừa bị người khác sửa.", e);
        }
        if (updated == 0) {
            throw new ConcurrentModificationException(
                    "Sản phẩm " + product.getSku() + " đã bị người khác sửa.", null);
        }
    }

    private static Product toProduct(ResultSet rs, int row) throws SQLException {
        return new Product(
                rs.getString("sku"),
                rs.getString("name"),
                rs.getLong("price"),
                rs.getBoolean("discontinued"),
                rs.getLong("version"));
    }

    /** Trong LIKE, "%" và "_" là ký tự đại diện. Người dùng gõ chúng thì phải tìm đúng ký tự đó. */
    private static String escapeLike(String text) {
        return text.replace("!", "!!").replace("%", "!%").replace("_", "!_");
    }
}
