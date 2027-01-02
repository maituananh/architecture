package com.example.workbook.wallet;

/** Số tiền, tính bằng đồng. Value object: hai số tiền bằng nhau là một, không ai hỏi "tờ nào". */
public record Money(long dong) {

    static final Money ZERO = new Money(0);

    public Money {
        if (dong < 0) {
            throw new IllegalArgumentException("Số tiền không được âm");
        }
    }

    Money plus(Money other) {
        return new Money(dong + other.dong);
    }

    Money minus(Money other) {
        return new Money(dong - other.dong);
    }

    boolean isMoreThan(Money other) {
        return dong > other.dong;
    }
}
