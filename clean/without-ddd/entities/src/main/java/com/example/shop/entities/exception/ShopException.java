package com.example.shop.entities.exception;

/**
 * Một quy tắc nghiệp vụ không cho phép làm việc này.
 *
 * <p>Lõi chỉ nói sai ở đâu, bằng tên class. Đổi sang HTTP status nào là việc của phần web ở vòng ngoài.
 *
 * <p>{@code sealed} nghĩa là danh sách dưới đây là đầy đủ. Nhờ vậy phần web quên đổi một lỗi nào
 * đó sang HTTP thì không biên dịch được.
 */
public abstract sealed class ShopException extends RuntimeException
        permits OrderNotFoundException,
                OrderLineNotFoundException,
                ProductNotFoundException,
                OrderEmptyException,
                OrderNotEditableException,
                InvalidOrderStateException,
                QuantityLimitExceededException,
                OrderTotalLimitExceededException,
                ProductAlreadyExistsException,
                ProductDiscontinuedException,
                InsufficientStockException,
                IdempotencyKeyReusedException {

    protected ShopException(String message) {
        super(message);
    }
}
