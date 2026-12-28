package com.example.shop.contract;

import static com.example.shop.contract.ShopFixtures.JEANS_PRICE;
import static com.example.shop.contract.ShopFixtures.SHIRT_PRICE;
import static com.example.shop.contract.ShopFixtures.newKey;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Hai request đến cùng lúc.
 *
 * <p>Không thể biết request nào tới trước, nên các test chỉ khẳng định điều đúng trong MỌI thứ tự.
 */
abstract class ConcurrencyContract extends ContractGroup {

    @Test
    @DisplayName("X1: Hai đơn giành món cuối cùng thì đúng một đơn được")
    void sellsLastItemOnce() throws Exception {
        String shirt = given.productInStock(SHIRT_PRICE, 1);
        String first = given.draftOrderWith(shirt, 1);
        String second = given.draftOrderWith(shirt, 1);

        List<ApiResponse> responses =
                together(
                        () -> shop.confirm(first, newKey(), "tok_ok"),
                        () -> shop.confirm(second, newKey(), "tok_ok"));

        assertThat(responses).extracting(ApiResponse::status).containsExactlyInAnyOrder(200, 409);
        failed(responses).expectProblem(409, "INSUFFICIENT_STOCK");
        assertStock(shirt, 1, 1);
    }

    @Test
    @DisplayName("X2: Bấm xác nhận hai lần cùng key thì chỉ thu tiền một lần")
    void chargesOnceForSameKey() throws Exception {
        String shirt = given.productInStock(SHIRT_PRICE, 10);
        String orderNumber = given.draftOrderWith(shirt, 2);
        String key = newKey();

        List<ApiResponse> responses =
                together(
                        () -> shop.confirm(orderNumber, key, "tok_ok"),
                        () -> shop.confirm(orderNumber, key, "tok_ok"));

        responses.forEach(response -> response.expectStatus(200));
        assertThat(responses.get(0).text("paymentReference"))
                .isNotBlank()
                .isEqualTo(responses.get(1).text("paymentReference"));
        assertStock(shirt, 10, 2);
    }

    @Test
    @DisplayName("X3: Cùng đơn, hai key khác nhau thì chỉ một lần xác nhận được")
    void confirmsOnceForDifferentKeys() throws Exception {
        String shirt = given.productInStock(SHIRT_PRICE, 10);
        String orderNumber = given.draftOrderWith(shirt, 2);

        List<ApiResponse> responses =
                together(
                        () -> shop.confirm(orderNumber, newKey(), "tok_ok"),
                        () -> shop.confirm(orderNumber, newKey(), "tok_ok"));

        assertThat(responses).extracting(ApiResponse::status).containsExactlyInAnyOrder(200, 409);
        failed(responses).expectProblem(409, "INVALID_ORDER_STATE");
        assertStock(shirt, 10, 2);
    }

    @Test
    @DisplayName("X4: Hai đơn chứa cùng sản phẩm theo thứ tự ngược nhau không khoá chết nhau")
    void doesNotDeadlock() throws Exception {
        int rounds = 10;
        String shirt = given.productInStock(SHIRT_PRICE, 100);
        String jeans = given.productInStock(JEANS_PRICE, 100);

        for (int round = 0; round < rounds; round++) {
            String shirtFirst = given.draftOrderWith(shirt, 1);
            shop.addLine(shirtFirst, jeans, 1).expectStatus(200);
            String jeansFirst = given.draftOrderWith(jeans, 1);
            shop.addLine(jeansFirst, shirt, 1).expectStatus(200);

            together(
                            () -> shop.confirm(shirtFirst, newKey(), "tok_ok"),
                            () -> shop.confirm(jeansFirst, newKey(), "tok_ok"))
                    .forEach(response -> response.expectStatus(200));
        }

        assertStock(shirt, 100, 2L * rounds);
        assertStock(jeans, 100, 2L * rounds);
    }

    @Test
    @DisplayName("X5: Thêm dòng đúng lúc xác nhận thì số hàng giữ vẫn khớp với đơn")
    void reservesExactlyWhatWasConfirmed() throws Exception {
        for (int round = 0; round < 10; round++) {
            String shirt = given.productInStock(SHIRT_PRICE, 100);
            String orderNumber = given.draftOrderWith(shirt, 2);

            List<ApiResponse> responses =
                    together(
                            () -> shop.confirm(orderNumber, newKey(), "tok_ok"),
                            () -> shop.addLine(orderNumber, shirt, 1));

            responses.get(0).expectStatus(200);
            assertThat(responses.get(1).status()).isIn(200, 409);
            long confirmedQuantity =
                    shop.getOrder(orderNumber).lines().get(0).get("quantity").asLong();
            assertStock(shirt, 100, confirmedQuantity);
        }
    }

    private static ApiResponse failed(List<ApiResponse> responses) {
        return responses.stream()
                .filter(response -> response.status() != 200)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Không có request nào bị từ chối"));
    }

    /** Cho mọi lời gọi xuất phát cùng một lúc, rồi trả kết quả theo đúng thứ tự truyền vào. */
    @SafeVarargs
    private static List<ApiResponse> together(Callable<ApiResponse>... calls) throws Exception {
        CountDownLatch everyoneReady = new CountDownLatch(calls.length);
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<ApiResponse>> futures =
                    List.of(calls).stream()
                            .map(
                                    call ->
                                            executor.submit(
                                                    () -> {
                                                        everyoneReady.countDown();
                                                        everyoneReady.await();
                                                        return call.call();
                                                    }))
                            .toList();
            return List.of(futures.get(0).get(), futures.get(1).get());
        }
    }
}
