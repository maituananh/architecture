package com.example.shop.infrastructure.persistence.inventory;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

interface ProductSpringDataRepository extends JpaRepository<ProductJpaEntity, String> {

    /** Dấu "!" đứng trước ký tự nào thì ký tự đó được hiểu là chữ thường, không phải ký tự đại diện. */
    @Query(
            """
            select p from ProductJpaEntity p
            where lower(p.name) like lower(concat('%', :escapedText, '%')) escape '!'
              and (p.discontinued = false or :includeDiscontinued = true)
            order by p.sku
            """)
    Page<ProductJpaEntity> search(
            String escapedText, boolean includeDiscontinued, Pageable pageable);
}
