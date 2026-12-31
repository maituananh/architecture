package com.example.shop.ordering.domain;

public final class OrderTotalLimitExceededException extends OrderingException {

    public OrderTotalLimitExceededException(long maxTotal) {
        super("Tổng tiền hàng của đơn không quá " + maxTotal + " đồng.");
    }
}
