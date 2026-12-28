package com.example.shop.adapters.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import com.example.shop.application.ConcurrentModificationException;
import com.example.shop.inventory.application.boundary.ManageProductsInputBoundary;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

/**
 * Hai mã lỗi không tạo được ổn định qua HTTP thật, nên thử riêng ở đây.
 *
 * <p>Không cần khởi động Spring: controller chỉ phụ thuộc input boundary, thay bằng bản giả là xong.
 */
@DisplayName("Đổi lỗi sang HTTP")
class ApiExceptionHandlerTest {

    private final ManageProductsInputBoundary products = mock(ManageProductsInputBoundary.class);

    private final MockMvcTester mvc =
            MockMvcTester.of(
                    List.of(new ProductController(products)),
                    builder -> builder.setControllerAdvice(new ApiExceptionHandler()).build());

    @Test
    @DisplayName("Hai người sửa cùng lúc thì người sau nhận 409 CONCURRENT_MODIFICATION")
    void reportsConcurrentModification() {
        when(products.get("AO"))
                .thenThrow(new ConcurrentModificationException("bảng products", null));

        MvcTestResult response = getProduct();

        assertProblem(response, 409, "CONCURRENT_MODIFICATION");
        assertThat(response).bodyText().doesNotContain("bảng products");
    }

    @Test
    @DisplayName("Lỗi không lường trước thì trả 500, không lộ chi tiết bên trong")
    void hidesInternalDetails() {
        when(products.get("AO")).thenThrow(new IllegalStateException("mật khẩu database là 123"));

        MvcTestResult response = getProduct();

        assertProblem(response, 500, "INTERNAL_ERROR");
        assertThat(response)
                .bodyText()
                .doesNotContain("mật khẩu", "IllegalStateException", "com.example.shop");
    }

    private MvcTestResult getProduct() {
        return mvc.get().uri("/api/products/AO").exchange();
    }

    private static void assertProblem(MvcTestResult response, int status, String code) {
        assertThat(response).hasStatus(status).hasContentType("application/problem+json");
        assertThat(response).bodyJson().extractingPath("$.code").isEqualTo(code);
    }
}
