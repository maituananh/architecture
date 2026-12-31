package com.example.shop.domain.model.exception;

public final class OrderTotalLimitExceededException extends ShopException {

    public OrderTotalLimitExceededException(long maxTotal) {
        super("Tổng tiền hàng của đơn không quá " + maxTotal + " đồng.");
    }
}
