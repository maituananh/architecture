package com.example.shop.contract;

import java.net.URI;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;

/**
 * Bộ contract test mà MỌI project phải pass (docs/adr/002-contract-test-qua-http.md).
 *
 * <p>Mỗi project viết một lớp con: khởi động ứng dụng thật rồi trả về địa chỉ qua {@link #baseUri}.
 * Vì chỉ nói chuyện qua HTTP, bộ test này chứng minh các project giống nhau về hành vi, nên mọi
 * khác biệt còn lại là do kiến trúc và cách mô hình hoá.
 */
public abstract class ShopApiContract {

    protected abstract URI baseUri();

    @Nested
    @DisplayName("Sản phẩm")
    class Products extends ProductContract {
        @Override
        protected URI baseUri() {
            return ShopApiContract.this.baseUri();
        }
    }

    @Nested
    @DisplayName("Tồn kho")
    class Inventory extends InventoryContract {
        @Override
        protected URI baseUri() {
            return ShopApiContract.this.baseUri();
        }
    }

    @Nested
    @DisplayName("Đơn nháp")
    class DraftOrders extends DraftOrderContract {
        @Override
        protected URI baseUri() {
            return ShopApiContract.this.baseUri();
        }
    }

    @Nested
    @DisplayName("Xác nhận đơn")
    class OrderConfirmation extends OrderConfirmationContract {
        @Override
        protected URI baseUri() {
            return ShopApiContract.this.baseUri();
        }
    }

    @Nested
    @DisplayName("Vòng đời đơn")
    class OrderLifecycle extends OrderLifecycleContract {
        @Override
        protected URI baseUri() {
            return ShopApiContract.this.baseUri();
        }
    }

    @Nested
    @DisplayName("Đồng thời")
    class Concurrency extends ConcurrencyContract {
        @Override
        protected URI baseUri() {
            return ShopApiContract.this.baseUri();
        }
    }

    @Nested
    @DisplayName("Định dạng lỗi")
    class ErrorFormat extends ErrorFormatContract {
        @Override
        protected URI baseUri() {
            return ShopApiContract.this.baseUri();
        }
    }
}
