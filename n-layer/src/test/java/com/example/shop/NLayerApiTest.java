package com.example.shop;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.shop.contract.ShopApiContract;
import com.example.shop.dto.CreateOrderRequest;
import com.example.shop.dto.ShippingAddressDto;
import com.example.shop.entity.PaymentAttempt;
import com.example.shop.repository.PaymentAttemptJpaRepository;
import com.example.shop.service.OrderService;
import java.net.URI;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.dao.DataIntegrityViolationException;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** Chạy toàn bộ contract test trên ứng dụng thật, database thật. */
@DisplayName("API của n-layer")
class NLayerApiTest extends ShopApiContract {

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

    /**
     * Hai đơn gửi cùng một key đúng lúc thì cả hai đều thấy "key chưa dùng". Đơn lưu sau phải bị từ
     * chối. Nếu nó ghi đè được, hai đơn sẽ cùng được xác nhận bằng một lần thu tiền.
     */
    @Test
    @DisplayName("Kết quả của một Idempotency-Key không bao giờ bị ghi đè")
    void neverOverwritesPaymentAttempt() {
        PaymentAttemptJpaRepository attempts =
                application.getBean(PaymentAttemptJpaRepository.class);
        String firstOrder = createOrder();
        String secondOrder = createOrder();
        attempts.save(PaymentAttempt.approved("same-key", firstOrder, "PAY-1"));

        assertThatThrownBy(
                        () ->
                                attempts.save(
                                        PaymentAttempt.approved("same-key", secondOrder, "PAY-1")))
                .isInstanceOf(DataIntegrityViolationException.class);

        assertThat(attempts.findById("same-key").orElseThrow().getOrderNumber())
                .isEqualTo(firstOrder);
    }

    private static String createOrder() {
        ShippingAddressDto address =
                new ShippingAddressDto("Nguyễn Văn An", "0901234567", "12 Lý Thường Kiệt", "Hà Nội");
        return application
                .getBean(OrderService.class)
                .create(new CreateOrderRequest("an@example.com", address))
                .orderNumber();
    }

    @Override
    protected URI baseUri() {
        String port = application.getEnvironment().getProperty("local.server.port");
        return URI.create("http://localhost:" + port);
    }
}
