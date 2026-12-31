package com.example.shop.adapters.cli;

import com.example.shop.usecases.boundary.ConfirmOrderOutputBoundary;
import com.example.shop.usecases.model.OrderOutput;

/**
 * Presenter của kênh dòng lệnh. Không dùng lại được presenter của web: cái đó trả về body JSON và ném
 * lỗi HTTP.
 */
class ConfirmOrderConsolePresenter implements ConfirmOrderOutputBoundary {

    private String text;

    @Override
    public void confirmed(OrderOutput order) {
        text = "CONFIRMED";
    }

    @Override
    public void paymentDeclined(String orderNumber, String reason) {
        text = "DECLINED";
    }

    /** Gọi sau khi use case chạy xong. */
    String text() {
        return text;
    }
}
