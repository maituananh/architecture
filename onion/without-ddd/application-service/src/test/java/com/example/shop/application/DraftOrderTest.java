package com.example.shop.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.shop.application.fake.InMemoryShop;
import com.example.shop.application.ProductApplicationService.UpdateProductCommand;
import com.example.shop.application.view.OrderView;
import com.example.shop.domain.model.OrderStatus;
import com.example.shop.domain.model.exception.OrderLineNotFoundException;
import com.example.shop.domain.model.exception.OrderNotEditableException;
import com.example.shop.domain.model.exception.OrderNotFoundException;
import com.example.shop.domain.model.exception.ProductDiscontinuedException;
import com.example.shop.domain.model.exception.ProductNotFoundException;
import com.example.shop.domain.model.exception.QuantityLimitExceededException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Đơn nháp")
class DraftOrderTest {

    private final InMemoryShop shop = new InMemoryShop();

    @Test
    @DisplayName("Đơn mới là đơn nháp, chưa có dòng nào, tổng bằng 0")
    void createsDraft() {
        OrderView order = shop.order(shop.draftOrder());

        assertThat(order.status()).isEqualTo(OrderStatus.DRAFT);
        assertThat(order.lines()).isEmpty();
        assertThat(order.total()).isZero();
        assertThat(order.createdAt()).isEqualTo(InMemoryShop.NOW);
    }

    @Test
    @DisplayName("Xem hoặc sửa đơn không có thì báo không tìm thấy")
    void reportsUnknownOrder() {
        shop.product("AO", 200_000);

        assertThatThrownBy(() -> shop.order("ORD-404")).isInstanceOf(OrderNotFoundException.class);
        assertThatThrownBy(() -> shop.addLine("ORD-404", "AO", 1))
                .isInstanceOf(OrderNotFoundException.class);
    }

    @Test
    @DisplayName("R2: Đơn nháp thêm và xoá dòng được")
    void editsDraft() {
        shop.product("AO", 200_000);
        String orderNumber = shop.draftOrderWith("AO", 2);

        shop.removeLine(orderNumber, "AO");

        assertThat(shop.order(orderNumber).lines()).isEmpty();
    }

    @Test
    @DisplayName("R2: Đơn đã xác nhận thì không thêm, không xoá dòng được")
    void rejectsEditingConfirmedOrder() {
        shop.productInStock("AO", 200_000, 10);
        String orderNumber = shop.confirmedOrderWith("AO", 2);

        assertThatThrownBy(() -> shop.addLine(orderNumber, "AO", 1))
                .isInstanceOf(OrderNotEditableException.class);
        assertThatThrownBy(() -> shop.removeLine(orderNumber, "AO"))
                .isInstanceOf(OrderNotEditableException.class);
        assertThat(shop.order(orderNumber).total()).isEqualTo(400_000);
    }

    @Test
    @DisplayName("R4: Một dòng được tối đa 10.000, tính cả phần cộng dồn")
    void acceptsQuantityUpToLimit() {
        // Đơn giá nhỏ để 10.000 cái không chạm trần tổng tiền 100.000.000đ.
        shop.product("AO", 1_000);
        String orderNumber = shop.draftOrderWith("AO", 9_999);

        assertThat(shop.addLine(orderNumber, "AO", 1).lines().getFirst().quantity())
                .isEqualTo(10_000);
    }

    @Test
    @DisplayName("R4: Vượt 10.000 hoặc dưới 1 thì bị từ chối và đơn không đổi")
    void rejectsQuantityOutOfRange() {
        // Đơn giá nhỏ để 10.000 cái không chạm trần tổng tiền 100.000.000đ.
        shop.product("AO", 1_000);
        String orderNumber = shop.draftOrderWith("AO", 9_999);

        for (int quantity : new int[] {2, 0, -1, Integer.MAX_VALUE}) {
            assertThatThrownBy(() -> shop.addLine(orderNumber, "AO", quantity))
                    .as("thêm %d", quantity)
                    .isInstanceOf(QuantityLimitExceededException.class);
        }
        assertThat(shop.order(orderNumber).lines().getFirst().quantity()).isEqualTo(9_999);
    }

    @Test
    @DisplayName("R5: Không thêm được sản phẩm đã ngừng bán hoặc không có")
    void rejectsUnsellableProduct() {
        shop.product("AO", 200_000);
        shop.products.discontinue("AO");
        String orderNumber = shop.draftOrder();

        assertThatThrownBy(() -> shop.addLine(orderNumber, "AO", 1))
                .isInstanceOf(ProductDiscontinuedException.class);
        assertThatThrownBy(() -> shop.addLine(orderNumber, "QUAN", 1))
                .isInstanceOf(ProductNotFoundException.class);
    }

    @Test
    @DisplayName("R6, R7: Thêm lại thì cộng số lượng vào dòng cũ và giữ đơn giá cũ")
    void mergesLineAndKeepsOldPrice() {
        shop.product("AO", 200_000);
        String orderNumber = shop.draftOrderWith("AO", 2);
        shop.products.update(new UpdateProductCommand("AO", "Áo mới", 250_000));

        OrderView order = shop.addLine(orderNumber, "AO", 1);

        assertThat(order.lines()).hasSize(1);
        assertThat(order.lines().getFirst().quantity()).isEqualTo(3);
        assertThat(order.lines().getFirst().unitPrice()).isEqualTo(200_000);
    }

    @Test
    @DisplayName("R6: Đơn mới lấy giá mới")
    void usesCurrentPriceForNewLine() {
        shop.product("AO", 200_000);
        shop.products.update(new UpdateProductCommand("AO", "Áo mới", 250_000));

        assertThat(shop.order(shop.draftOrderWith("AO", 1)).total()).isEqualTo(250_000);
    }

    @Test
    @DisplayName("R8: Tổng tiền luôn bằng tổng các dòng, sau khi thêm và sau khi xoá")
    void keepsTotalInSync() {
        shop.product("AO", 200_000);
        shop.product("QUAN", 350_000);
        String orderNumber = shop.draftOrderWith("AO", 2);

        assertThat(shop.addLine(orderNumber, "QUAN", 1).total()).isEqualTo(750_000);
        assertThat(shop.removeLine(orderNumber, "AO").total()).isEqualTo(350_000);
    }

    @Test
    @DisplayName("Xoá dòng không có trong đơn thì báo không tìm thấy")
    void reportsMissingLine() {
        String orderNumber = shop.draftOrder();

        assertThatThrownBy(() -> shop.removeLine(orderNumber, "AO"))
                .isInstanceOf(OrderLineNotFoundException.class);
    }
}
