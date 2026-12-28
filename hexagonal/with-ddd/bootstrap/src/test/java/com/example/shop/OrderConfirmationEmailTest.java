package com.example.shop;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.shop.adapter.email.FakeEmailAdapter;
import com.example.shop.application.TransactionRunner;
import com.example.shop.notification.application.port.out.EmailSender.Email;
import com.example.shop.ordering.api.OrderConfirmedNotice;
import com.example.shop.ordering.application.port.out.OrderNoticePublisher;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

@DisplayName("Email khi đơn được xác nhận (D16, D26)")
@ExtendWith(OutputCaptureExtension.class)
class OrderConfirmationEmailTest extends ShopApplicationTest {

    @Test
    @DisplayName("D16: Xác nhận thì gửi đúng một email; gửi lại cùng Idempotency-Key không gửi thêm")
    void sendsExactlyOneEmail() {
        String order = orderReadyToConfirm("an@example.com");

        confirm(order, "key-" + order, "tok_ok");
        confirm(order, "key-" + order, "tok_ok");

        assertThat(emailsAbout(order))
                .singleElement()
                .satisfies(
                        email -> {
                            assertThat(email.to()).isEqualTo("an@example.com");
                            assertThat(email.body()).contains("200000");
                        });
    }

    @Test
    @DisplayName("D16: Thanh toán bị từ chối hoặc cổng hỏng thì không có email")
    void sendsNothingWhenNotConfirmed() {
        String order = orderReadyToConfirm("an@example.com");

        assertThat(tryConfirm(order, "declined-" + order, "tok_declined").status()).isEqualTo(402);
        assertThat(tryConfirm(order, "error-" + order, "tok_error").status()).isEqualTo(502);

        assertThat(emailsAbout(order)).isEmpty();
    }

    @Test
    @DisplayName("D16: Chỉ gửi sau khi commit; transaction rollback thì không gửi")
    void sendsOnlyAfterCommit() {
        TransactionRunner transaction = bean(TransactionRunner.class);
        OrderNoticePublisher publisher = bean(OrderNoticePublisher.class);

        transaction.call(
                () -> {
                    publisher.publish(notice("ORD-90000001"));
                    assertThat(emailsAbout("ORD-90000001")).isEmpty();
                    return null;
                });
        assertThatThrownBy(
                        () ->
                                transaction.call(
                                        () -> {
                                            publisher.publish(notice("ORD-90000002"));
                                            throw new IllegalStateException("Hỏng sau khi phát");
                                        }))
                .isInstanceOf(IllegalStateException.class);

        assertThat(emailsAbout("ORD-90000001")).hasSize(1);
        assertThat(emailsAbout("ORD-90000002")).isEmpty();
    }

    @Test
    @DisplayName("D16: Gửi email lỗi thì đơn vẫn CONFIRMED")
    void staysConfirmedWhenTheEmailFails(CapturedOutput output) {
        String order = orderReadyToConfirm("fail@example.com");

        Map<String, Object> confirmed = confirm(order, "key-" + order, "tok_ok");

        assertThat(confirmed).containsEntry("status", "CONFIRMED");
        assertThat(get("/api/orders/" + order)).containsEntry("status", "CONFIRMED");
        assertThat(emailsAbout(order)).isEmpty();
        assertThat(output).contains("Không gửi được email cho đơn " + order);
    }

    private String orderReadyToConfirm(String customerEmail) {
        String sku = productInStock(100_000, 5);
        Map<String, Object> body = newOrderBody(null);
        body.put("customerEmail", customerEmail);
        String order = createOrderWith(body);
        addLine(order, sku, 2);
        return order;
    }

    private static OrderConfirmedNotice notice(String orderNumber) {
        return new OrderConfirmedNotice(orderNumber, "an@example.com", 1_000);
    }

    private static List<Email> emailsAbout(String orderNumber) {
        return bean(FakeEmailAdapter.class).sent().stream()
                .filter(email -> email.subject().contains(orderNumber))
                .toList();
    }
}
