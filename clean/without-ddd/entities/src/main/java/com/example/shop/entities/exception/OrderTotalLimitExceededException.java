package com.example.shop.entities.exception;

public final class OrderTotalLimitExceededException extends ShopException {

    public OrderTotalLimitExceededException(long maxTotal) {
        super("Tổng tiền hàng của đơn không quá " + maxTotal + " đồng.");
    }
}
