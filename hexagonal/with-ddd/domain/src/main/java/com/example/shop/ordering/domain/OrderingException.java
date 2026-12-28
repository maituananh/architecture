package com.example.shop.ordering.domain;

/** Lỗi nghiệp vụ của context Ordering. */
public abstract sealed class OrderingException extends RuntimeException
        permits OrderNotFoundException,
                OrderLineNotFoundException,
                OrderEmptyException,
                OrderNotEditableException,
                InvalidOrderStateException,
                QuantityLimitExceededException,
                UnknownPromotionException {

    protected OrderingException(String message) {
        super(message);
    }
}
