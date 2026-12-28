package com.example.shop.inventory.domain;

/**
 * Lỗi nghiệp vụ của context Inventory.
 *
 * <p>Mỗi context có họ lỗi riêng. {@code sealed} để nơi đổi lỗi sang HTTP không thể bỏ sót.
 */
public abstract sealed class InventoryException extends RuntimeException
        permits ProductNotFoundException,
                ProductDiscontinuedException,
                ProductAlreadyExistsException,
                InsufficientStockException {

    protected InventoryException(String message) {
        super(message);
    }
}
