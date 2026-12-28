package com.example.shop.ordering.domain;

public final class UnknownPromotionException extends OrderingException {

    public UnknownPromotionException(String code) {
        super("Không có mã khuyến mãi " + code + ".");
    }
}
