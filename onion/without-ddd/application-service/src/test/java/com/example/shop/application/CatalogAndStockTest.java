package com.example.shop.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.shop.application.fake.InMemoryShop;
import com.example.shop.application.ProductApplicationService.SearchProductsQuery;
import com.example.shop.application.ProductApplicationService.UpdateProductCommand;
import com.example.shop.application.InventoryApplicationService.ReceiveStockCommand;
import com.example.shop.application.InventoryApplicationService.ReceiveStockCommand.Item;
import com.example.shop.domain.model.exception.InsufficientStockException;
import com.example.shop.domain.model.exception.ProductAlreadyExistsException;
import com.example.shop.domain.model.exception.ProductDiscontinuedException;
import com.example.shop.domain.model.exception.ProductNotFoundException;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Sản phẩm và tồn kho")
class CatalogAndStockTest {

    private final InMemoryShop shop = new InMemoryShop();

    @Test
    @DisplayName("R13: SKU mới thì tạo được, và có ngay một dòng tồn bằng 0")
    void createsProductWithEmptyStock() {
        shop.product("AO", 200_000);

        assertThat(shop.products.get("AO").price()).isEqualTo(200_000);
        assertThat(shop.stockOf("AO").onHand()).isZero();
    }

    @Test
    @DisplayName("R13: SKU không được dùng lại, kể cả khi sản phẩm cũ đã ngừng bán")
    void neverReusesSku() {
        shop.product("AO", 200_000);
        shop.products.discontinue("AO");

        assertThatThrownBy(() -> shop.product("AO", 1))
                .isInstanceOf(ProductAlreadyExistsException.class);
    }

    @Test
    @DisplayName("Ngừng bán là xoá mềm: khuất khỏi danh sách nhưng vẫn xem được, và không sửa được nữa")
    void discontinuesProduct() {
        shop.product("AO", 200_000);

        shop.products.discontinue("AO");
        shop.products.discontinue("AO");

        assertThat(shop.products.get("AO").discontinued()).isTrue();
        assertThat(shop.products.search(new SearchProductsQuery("", false, 0, 20)).items())
                .isEmpty();
        assertThatThrownBy(
                        () -> shop.products.update(new UpdateProductCommand("AO", "Tên mới", 1)))
                .isInstanceOf(ProductDiscontinuedException.class);
    }

    @Test
    @DisplayName("Phiếu nhập có một SKU trùng thì cộng lại")
    void sumsRepeatedSku() {
        shop.product("AO", 200_000);

        shop.stock.receive(new ReceiveStockCommand(List.of(new Item("AO", 3), new Item("AO", 4))));

        assertThat(shop.stockOf("AO").onHand()).isEqualTo(7);
    }

    @Test
    @DisplayName("Phiếu nhập có một SKU sai thì không sản phẩm nào được nhập")
    void receiptIsAllOrNothing() {
        shop.product("AO", 200_000);
        ReceiveStockCommand receipt =
                new ReceiveStockCommand(List.of(new Item("AO", 3), new Item("QUAN", 4)));

        assertThatThrownBy(() -> shop.stock.receive(receipt))
                .isInstanceOf(ProductNotFoundException.class);
        assertThat(shop.stockOf("AO").onHand()).isZero();
    }

    @Test
    @DisplayName("R9: Giữ được đúng tới món cuối cùng, và không bao giờ giữ quá tồn thật")
    void neverReservesMoreThanOnHand() {
        shop.productInStock("AO", 200_000, 3);
        shop.confirmedOrderWith("AO", 3);
        assertThat(shop.stockOf("AO").available()).isZero();
        String oneMore = shop.draftOrderWith("AO", 1);

        assertThatThrownBy(() -> shop.confirm(oneMore, "key-1"))
                .isInstanceOf(InsufficientStockException.class);
        assertThat(shop.stockOf("AO").reserved()).isEqualTo(3);
    }
}
