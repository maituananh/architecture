package com.example.shop.adapter.persistence;

import com.example.shop.sharedkernel.Quantity;
import com.example.shop.ordering.domain.ProductSnapshot;
import com.example.shop.ordering.domain.OrderNumber;
import com.example.shop.ordering.domain.OrderLine;
import com.example.shop.ordering.domain.EmailAddress;
import com.example.shop.ordering.domain.Address;
import com.example.shop.application.ConcurrentModificationException;
import com.example.shop.inventory.application.port.out.ProductRepository;
import com.example.shop.inventory.domain.Product;
import com.example.shop.inventory.domain.ProductAlreadyExistsException;
import com.example.shop.ordering.application.PaymentAttempt;
import com.example.shop.ordering.application.port.out.OrderNumberGenerator;
import com.example.shop.ordering.application.port.out.OrderRepository;
import com.example.shop.ordering.application.port.out.OrderSummaryQuery;
import com.example.shop.ordering.application.port.out.PaymentAttemptRepository;
import com.example.shop.ordering.domain.Order;
import com.example.shop.sharedkernel.Money;
import com.example.shop.sharedkernel.Sku;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import jakarta.persistence.EntityManagerFactory;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Supplier;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest(
        classes = PersistenceTestApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = {
            "spring.jpa.hibernate.ddl-auto=validate",
            "spring.jpa.properties.hibernate.generate_statistics=true"
        })
@DisplayName("Adapter lưu dữ liệu bằng JPA")
class JpaPersistenceAdapterTest {

    private static final PostgreSQLContainer DATABASE =
            new PostgreSQLContainer("postgres:18-alpine");

    static {
        DATABASE.start();
    }

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", DATABASE::getJdbcUrl);
        registry.add("spring.datasource.username", DATABASE::getUsername);
        registry.add("spring.datasource.password", DATABASE::getPassword);
    }

    @Autowired private OrderRepository orders;
    @Autowired private OrderNumberGenerator orderNumbers;
    @Autowired private OrderSummaryQuery summaries;
    @Autowired private ProductRepository products;
    @Autowired private PaymentAttemptRepository attempts;
    @Autowired private TransactionTemplate transaction;
    @Autowired private EntityManagerFactory entityManagerFactory;

    @Test
    @DisplayName("D13: Đổi dòng này lấy dòng khác cùng giá, tổng không đổi, version vẫn tăng")
    void bumpsVersionWhenOnlyLinesChange() {
        ProductSnapshot shirt = snapshot(newProduct());
        ProductSnapshot trousers = snapshot(newProduct());
        OrderNumber number = newOrder();
        Order order = read(number);
        order.addLine(shirt, new Quantity(1));
        Order saved = save(order);

        saved.removeLine(shirt.sku());
        saved.addLine(trousers, new Quantity(1));
        save(saved);

        assertThat(read(number).version()).isGreaterThan(saved.version());
    }

    @Test
    @DisplayName("D13: Lưu bản đơn đã cũ thì nhận ConcurrentModificationException")
    void rejectsStaleOrder() {
        OrderNumber number = newOrder();
        Order first = read(number);
        Order second = read(number);
        first.addLine(snapshot(newProduct()), new Quantity(1));
        save(first);

        second.addLine(snapshot(newProduct()), new Quantity(2));

        assertThatThrownBy(() -> save(second)).isInstanceOf(ConcurrentModificationException.class);
        assertThat(read(number).total()).isEqualTo(new Money(1_000));
    }

    @Test
    @DisplayName("findByNumberForUpdate chờ khoá xong thì thấy dòng đơn mới nhất")
    void seesLatestLinesAfterWaitingForTheLock() throws Exception {
        ProductSnapshot product = snapshot(newProduct());
        OrderNumber orderNumber = newOrder();
        CountDownLatch locked = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);

        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            Future<?> first =
                    executor.submit(
                            () ->
                                    inTransaction(
                                            () -> {
                                                Order order =
                                                        orders.findByNumberForUpdate(orderNumber)
                                                                .orElseThrow();
                                                order.addLine(product, new Quantity(3));
                                                orders.save(order);
                                                locked.countDown();
                                                await(release);
                                                return null;
                                            }));
            await(locked);
            Future<Order> second =
                    executor.submit(
                            () ->
                                    inTransaction(
                                            () ->
                                                    orders.findByNumberForUpdate(orderNumber)
                                                            .orElseThrow()));

            assertThatThrownBy(() -> second.get(500, TimeUnit.MILLISECONDS))
                    .as("người thứ hai phải đang chờ khoá")
                    .isInstanceOf(TimeoutException.class);
            release.countDown();
            first.get(10, TimeUnit.SECONDS);

            assertThat(second.get(10, TimeUnit.SECONDS).lines())
                    .extracting(OrderLine::quantity)
                    .containsExactly(new Quantity(3));
        }
    }

    @Test
    @DisplayName("Danh sách đơn không tải từng đơn: chỉ một câu đọc và một câu đếm")
    void listsWithoutLoadingEveryOrder() {
        for (int i = 0; i < 3; i++) {
            newOrder();
        }
        Statistics statistics =
                entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        statistics.clear();

        assertThat(summaries.find(null, 0, 2).items()).hasSize(2);

        assertThat(statistics.getPrepareStatementCount()).isEqualTo(2);
        assertThat(statistics.getEntityLoadCount()).isZero();
    }

    @Test
    @DisplayName("Kết quả của một Idempotency-Key không bao giờ bị ghi đè")
    void neverOverwritesPaymentAttempt() {
        OrderNumber firstOrder = newOrder();
        OrderNumber secondOrder = newOrder();
        String key = UUID.randomUUID().toString();
        inTransaction(
                () -> {
                    attempts.save(PaymentAttempt.approved(key, firstOrder, "PAY-1"));
                    return null;
                });

        assertThatThrownBy(
                        () ->
                                inTransaction(
                                        () -> {
                                            attempts.save(
                                                    PaymentAttempt.approved(
                                                            key, secondOrder, "PAY-1"));
                                            return null;
                                        }))
                .isInstanceOf(ConcurrentModificationException.class);
        assertThat(attempts.findByKey(key).orElseThrow().orderNumber()).isEqualTo(firstOrder);
    }

    @Test
    @DisplayName("Thêm sản phẩm trùng SKU thì báo ProductAlreadyExistsException")
    void rejectsDuplicateSku() {
        Sku sku = newProduct();

        assertThatThrownBy(
                        () ->
                                inTransaction(
                                        () -> {
                                            products.add(Product.createNew(sku, "Áo", new Money(1)));
                                            return null;
                                        }))
                .isInstanceOf(ProductAlreadyExistsException.class);
    }

    // ----- Phần dùng chung -----

    private Sku newProduct() {
        Sku sku = new Sku("SKU-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase());
        return inTransaction(
                () -> {
                    products.add(Product.createNew(sku, "Áo", new Money(1_000)));
                    return sku;
                });
    }

    private static ProductSnapshot snapshot(Sku sku) {
        return new ProductSnapshot(sku, "Áo", new Money(1_000));
    }

    private OrderNumber newOrder() {
        return inTransaction(
                () ->
                        orders.save(
                                        Order.createDraft(
                                                orderNumbers.next(),
                                                new EmailAddress("an@example.com"),
                                                new Address("An", "0901234567", "12 Lý", "Hà Nội"),
                                                Instant.now().truncatedTo(ChronoUnit.MICROS),
                                                null))
                                .number());
    }

    private Order read(OrderNumber number) {
        return inTransaction(() -> orders.findByNumber(number).orElseThrow());
    }

    private Order save(Order order) {
        return inTransaction(() -> orders.save(order));
    }

    private <T> T inTransaction(Supplier<T> work) {
        return transaction.execute(status -> work.get());
    }

    private static void await(CountDownLatch latch) {
        try {
            if (!latch.await(10, TimeUnit.SECONDS)) {
                throw new AssertionError("Chờ quá lâu");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AssertionError(e);
        }
    }
}
