package com.example.shop.repository;

import com.example.shop.entity.Product;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class ProductRepository {

    private final JdbcClient jdbc;

    public ProductRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<Product> findById(String sku) {
        return jdbc.sql("select * from products where sku = ?")
                .param(sku)
                .query(ProductRepository::toProduct)
                .optional();
    }

    /** Sản phẩm mới thì insert, để khoá chính chặn SKU trùng. Sản phẩm cũ thì so version. */
    public Product save(Product product) {
        if (product.getVersion() == null) {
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
            product.setVersion(0);
            return product;
        }
        int updated =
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
        if (updated == 0) {
            throw new OptimisticLockingFailureException(
                    "Sản phẩm " + product.getSku() + " đã bị người khác sửa.");
        }
        product.setVersion(product.getVersion() + 1);
        return product;
    }

    /** Dấu "!" đứng trước ký tự nào thì ký tự đó được hiểu là chữ thường, không phải ký tự đại diện. */
    public Page<Product> search(String escapedText, boolean includeDiscontinued, Pageable pageable) {
        String where =
                """
                 where lower(name) like lower('%' || :text || '%') escape '!'
                   and (discontinued = false or :all)
                """;
        List<Product> items =
                jdbc.sql("select * from products" + where + " order by sku limit :size offset :offset")
                        .param("text", escapedText)
                        .param("all", includeDiscontinued)
                        .param("size", pageable.getPageSize())
                        .param("offset", pageable.getOffset())
                        .query(ProductRepository::toProduct)
                        .list();
        long total =
                jdbc.sql("select count(*) from products" + where)
                        .param("text", escapedText)
                        .param("all", includeDiscontinued)
                        .query(Long.class)
                        .single();
        return new PageImpl<>(items, pageable, total);
    }

    private static Product toProduct(ResultSet rs, int row) throws SQLException {
        Product product =
                new Product(rs.getString("sku"), rs.getString("name"), rs.getLong("price"));
        product.setDiscontinued(rs.getBoolean("discontinued"));
        product.setVersion(rs.getLong("version"));
        return product;
    }
}
