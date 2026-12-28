package com.example.shop.notification.application.service;

import com.example.shop.notification.application.port.in.SendOrderConfirmationUseCase;
import com.example.shop.notification.application.port.out.EmailSender;
import com.example.shop.ordering.api.OrderConfirmedNotice;

/** Context gửi thông báo: chỉ biết {@link OrderConfirmedNotice}, không biết đơn hàng là gì. */
public class SendOrderConfirmationService implements SendOrderConfirmationUseCase {

    private final EmailSender emails;

    public SendOrderConfirmationService(EmailSender emails) {
        this.emails = emails;
    }

    @Override
    public void send(OrderConfirmedNotice notice) {
        emails.send(
                new EmailSender.Email(
                        notice.customerEmail(),
                        "Đơn " + notice.orderNumber() + " đã được xác nhận",
                        "Chúng tôi đã nhận " + notice.total() + " đồng. Đơn sẽ sớm được giao."));
    }
}
