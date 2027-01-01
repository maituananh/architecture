package com.example.shop.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.example.shop.entity.Order;
import com.example.shop.service.ConfirmOrderService;
import com.example.shop.service.OrderService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

/** Hai mã lỗi không tạo được ổn định qua HTTP thật, nên thử riêng ở đây với service giả. */
@WebMvcTest(OrderController.class)
@DisplayName("Đổi lỗi sang HTTP")
class GlobalExceptionHandlerTest {

    private static final String ORDER_NUMBER = "ORD-00000001";

    @Autowired private MockMvcTester mvc;

    @MockitoBean private OrderService orderService;

    @MockitoBean private ConfirmOrderService confirmOrderService;

    @Test
    @DisplayName("Hai người sửa cùng một đơn thì người sau nhận 409 CONCURRENT_MODIFICATION")
    void reportsOptimisticLockFailure() {
        when(orderService.get(ORDER_NUMBER))
                .thenThrow(new ObjectOptimisticLockingFailureException(Order.class, ORDER_NUMBER));

        assertProblem(getOrder(), 409, "CONCURRENT_MODIFICATION");
    }

    @Test
    @DisplayName("Hai request cùng thêm một bản ghi thì người sau nhận 409 CONCURRENT_MODIFICATION")
    void reportsUniqueConstraintFailure() {
        when(orderService.get(ORDER_NUMBER))
                .thenThrow(new DataIntegrityViolationException("duplicate key order_lines"));

        MvcTestResult response = getOrder();

        assertProblem(response, 409, "CONCURRENT_MODIFICATION");
        assertThat(response).bodyText().doesNotContain("order_lines");
    }

    @Test
    @DisplayName("Lỗi không lường trước thì trả 500, không lộ chi tiết bên trong")
    void hidesInternalDetails() {
        when(orderService.get(ORDER_NUMBER))
                .thenThrow(new IllegalStateException("mật khẩu database là 123"));

        MvcTestResult response = getOrder();

        assertProblem(response, 500, "INTERNAL_ERROR");
        assertThat(response)
                .bodyText()
                .doesNotContain("mật khẩu", "IllegalStateException", "com.example.shop");
    }

    private MvcTestResult getOrder() {
        return mvc.get().uri("/api/orders/" + ORDER_NUMBER).exchange();
    }

    private static void assertProblem(MvcTestResult response, int status, String code) {
        assertThat(response).hasStatus(status).hasContentType("application/problem+json");
        assertThat(response).bodyJson().extractingPath("$.code").isEqualTo(code);
    }
}
