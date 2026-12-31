package com.example.shop.infrastructure.persistence;

import com.example.shop.domain.service.OrderNumberGenerator;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/** Mã đơn lấy từ sequence của PostgreSQL, nên không trùng kể cả khi tạo đồng thời. */
@Component
class SequenceOrderNumberGenerator implements OrderNumberGenerator {

    private final JdbcClient jdbc;

    SequenceOrderNumberGenerator(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public String next() {
        return "ORD-%08d"
                .formatted(jdbc.sql("select nextval('order_number_seq')").query(Long.class).single());
    }
}
