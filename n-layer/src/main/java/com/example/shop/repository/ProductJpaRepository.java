package com.example.shop.repository;

import com.example.shop.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ProductJpaRepository extends JpaRepository<Product, String> {

    /** Dấu "!" đứng trước ký tự nào thì ký tự đó được hiểu là chữ thường, không phải ký tự đại diện. */
    @Query(
            """
            select p from Product p
            where lower(p.name) like lower(concat('%', :escapedText, '%')) escape '!'
              and (p.discontinued = false or :includeDiscontinued = true)
            order by p.sku
            """)
    Page<Product> search(String escapedText, boolean includeDiscontinued, Pageable pageable);
}
