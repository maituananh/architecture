package com.example.shop.adapters.web;

import static org.assertj.core.api.Assertions.assertThat;
import com.example.shop.adapters.web.dto.OrderResponse;
import com.example.shop.ordering.application.boundary.GetOrderInputBoundary;
import com.example.shop.ordering.application.boundary.GetOrderOutputBoundary;
import com.example.shop.ordering.application.model.OrderOutput;
import com.example.shop.ordering.domain.Address;
import com.example.shop.ordering.domain.OrderStatus;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Presenter giữ kết quả trong field. Nếu hai request dùng chung một presenter thì request này đọc nhầm
 * kết quả của request kia.
 */
@DisplayName("Presenter")
class PresenterPerRequestTest {

    private OrderController controller;
    private OrderResponseCapture second;

    private record OrderResponseCapture(String orderNumber) {}

    @Test
    @DisplayName("Mỗi request có presenter riêng, nên hai request chen nhau không lẫn kết quả")
    void keepsResultsApart() {
        // Interactor giả: đang xử lý request A thì request B chen vào và xong trước.
        GetOrderInputBoundary interactor =
                new GetOrderInputBoundary() {
                    @Override
                    public void getOrder(GetOrderInput input, GetOrderOutputBoundary output) {
                        output.present(order(input.orderNumber()));
                        if (input.orderNumber().equals("ORD-A")) {
                            second = new OrderResponseCapture(controller.get("ORD-B").orderNumber());
                        }
                    }
                };
        controller =
                new OrderController(
                        null, null, null, null, null, null, null, null, interactor, null);

        OrderResponse first = controller.get("ORD-A");

        assertThat(second.orderNumber()).isEqualTo("ORD-B");
        assertThat(first.orderNumber()).isEqualTo("ORD-A");
    }

    private static OrderOutput order(String number) {
        return new OrderOutput(
                number,
                OrderStatus.DRAFT,
                "an@example.com",
                new Address("An", "0901234567", "12 Lý", "Hà Nội"),
                List.of(),
                0,
                null,
                0,
                Instant.EPOCH);
    }
}
