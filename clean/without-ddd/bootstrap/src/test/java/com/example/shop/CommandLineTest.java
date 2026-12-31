package com.example.shop;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** Mỗi lệnh là một lần khởi động ứng dụng, đúng như người dùng gõ ở terminal. */
@DisplayName("Kênh dòng lệnh")
class CommandLineTest {

    private static final PostgreSQLContainer DATABASE =
            new PostgreSQLContainer("postgres:18-alpine");

    @BeforeAll
    static void startDatabase() {
        DATABASE.start();
    }

    @AfterAll
    static void stopDatabase() {
        DATABASE.stop();
    }

    @Test
    @DisplayName("create, add-line, confirm: đơn thành CONFIRMED")
    void confirmsAnOrderInThreeCommands() throws SQLException {
        String orderNumber = createOrder();
        String sku = newProductInStock();

        Result added = run("add-line", orderNumber, sku, "2");
        Result confirmed = run("confirm", orderNumber, "key-" + sku, "tok_ok");

        assertThat(added.out()).isEqualTo("400000");
        assertThat(confirmed.out()).isEqualTo("CONFIRMED");
        assertThat(confirmed.exitCode()).isZero();
        assertThat(statusOf(orderNumber)).isEqualTo("CONFIRMED");
    }

    @Test
    @DisplayName("Thêm 10.001 cái thì bị chặn: câu lỗi ra stderr, mã thoát 1")
    void rejectsTooLargeQuantity() throws SQLException {
        String orderNumber = createOrder();
        String sku = newProductInStock();

        Result added = run("add-line", orderNumber, sku, "10001");

        assertThat(added.exitCode()).isEqualTo(1);
        assertThat(added.err()).contains("10000");
        assertThat(added.out()).isEmpty();
        assertThat(query("select count(*) from order_lines where order_number = '" + orderNumber + "'"))
                .isEqualTo("0");
    }

    @Test
    @DisplayName("Thẻ bị từ chối thì in DECLINED và đơn thành PAYMENT_FAILED")
    void printsDeclined() throws SQLException {
        String orderNumber = createOrder();
        String sku = newProductInStock();
        run("add-line", orderNumber, sku, "1");

        Result confirmed = run("confirm", orderNumber, "key-" + sku, "tok_declined");

        assertThat(confirmed.out()).isEqualTo("DECLINED");
        assertThat(confirmed.exitCode()).isZero();
        assertThat(statusOf(orderNumber)).isEqualTo("PAYMENT_FAILED");
    }

    // ----- Phần dùng chung -----

    private record Result(int exitCode, String out, String err) {}

    private static String createOrder() {
        Result created =
                run("create", "an@example.com", "Nguyễn An", "0901234567", "12 Lý", "Hà Nội");
        assertThat(created.out()).matches("ORD-\\d{8}");
        return created.out();
    }

    private static Result run(String... command) {
        List<String> arguments =
                new ArrayList<>(
                        List.of(
                                "--spring.profiles.active=cli",
                                "--server.port=0",
                                "--spring.datasource.url=" + DATABASE.getJdbcUrl(),
                                "--spring.datasource.username=" + DATABASE.getUsername(),
                                "--spring.datasource.password=" + DATABASE.getPassword()));
        arguments.addAll(List.of(command));
        PrintStream originalOut = System.out;
        PrintStream originalErr = System.err;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayOutputStream err = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(out, true, StandardCharsets.UTF_8));
            System.setErr(new PrintStream(err, true, StandardCharsets.UTF_8));
            ConfigurableApplicationContext application =
                    SpringApplication.run(ShopApplication.class, arguments.toArray(String[]::new));
            String port = application.getEnvironment().getProperty("local.server.port");
            int exitCode = SpringApplication.exit(application);
            assertThat(port).as("profile cli không được mở cổng web").isNull();
            return new Result(
                    exitCode,
                    out.toString(StandardCharsets.UTF_8).strip(),
                    err.toString(StandardCharsets.UTF_8).strip());
        } finally {
            System.setOut(originalOut);
            System.setErr(originalErr);
        }
    }

    private static String newProductInStock() throws SQLException {
        String sku = "CLI-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        execute("insert into products values ('" + sku + "', 'Áo thun', 200000, false, 0)");
        execute("insert into stock values ('" + sku + "', 20000, 0)");
        return sku;
    }

    private static String statusOf(String orderNumber) throws SQLException {
        return query("select status from orders where order_number = '" + orderNumber + "'");
    }

    private static void execute(String sql) throws SQLException {
        try (Connection connection = connect();
                Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    private static String query(String sql) throws SQLException {
        try (Connection connection = connect();
                Statement statement = connection.createStatement();
                ResultSet result = statement.executeQuery(sql)) {
            result.next();
            return result.getString(1);
        }
    }

    private static Connection connect() throws SQLException {
        return DriverManager.getConnection(
                DATABASE.getJdbcUrl(), DATABASE.getUsername(), DATABASE.getPassword());
    }
}
