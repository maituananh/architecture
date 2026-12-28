package com.example.shop.ordering.domain;

import com.example.shop.sharedkernel.Money;

/** Cách tính số tiền được giảm. */
public sealed interface Discount {

    Money on(Money subtotal);

    /** Giảm theo phần trăm, làm tròn xuống đến đồng. */
    record PercentOff(int percent) implements Discount {

        @Override
        public Money on(Money subtotal) {
            return subtotal.percent(percent);
        }
    }

    /** Giảm một số tiền cố định, nhưng không quá tiền hàng. */
    record AmountOff(Money amount) implements Discount {

        @Override
        public Money on(Money subtotal) {
            return subtotal.isLessThan(amount) ? subtotal : amount;
        }
    }
}
