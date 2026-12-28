package com.example.shop;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.shop.contract.ShopApiContract;
import com.example.shop.ordering.application.port.out.PaymentPort;
import java.net.URI;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** Case D18: đổi cổng thanh toán bằng cấu hình thì toàn bộ contract test vẫn phải pass. */
@DisplayName("API của hexagonal/with-ddd với cổng LegacyPay")
class LegacyPaymentApiTest extends ShopApiContract {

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
                        "--shop.payment.provider=legacy",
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

    /** Gõ sai tên cấu hình thì ứng dụng lặng lẽ dùng cổng mặc định và mọi test vẫn xanh. */
    @Test
    @DisplayName("D18: Đúng là đang chạy bằng cổng LegacyPay")
    void reallyUsesTheLegacyGateway() {
        assertThat(application.getBean(PaymentPort.class).getClass().getSimpleName())
                .isEqualTo("LegacyPaymentAdapter");
    }
}
