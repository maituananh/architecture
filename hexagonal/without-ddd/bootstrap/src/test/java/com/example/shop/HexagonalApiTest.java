package com.example.shop;

import com.example.shop.contract.ShopApiContract;
import java.net.URI;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** Chạy toàn bộ contract test trên ứng dụng thật, database thật. */
@DisplayName("API của hexagonal/without-ddd")
class HexagonalApiTest extends ShopApiContract {

    private static final PostgreSQLContainer DATABASE =
            new PostgreSQLContainer("postgres:18-alpine");

    private static ConfigurableApplicationContext application;

    @BeforeAll
    static void startApplication() {
        DATABASE.start();
        application =
                SpringApplication.run(
                        ShopApplication.class,
                        "--server.port=0",
                        "--spring.datasource.url=" + DATABASE.getJdbcUrl(),
                        "--spring.datasource.username=" + DATABASE.getUsername(),
                        "--spring.datasource.password=" + DATABASE.getPassword());
    }

    @AfterAll
    static void stopApplication() {
        if (application != null) {
            application.close();
        }
        DATABASE.stop();
    }

    @Override
    protected URI baseUri() {
        String port = application.getEnvironment().getProperty("local.server.port");
        return URI.create("http://localhost:" + port);
    }
}
