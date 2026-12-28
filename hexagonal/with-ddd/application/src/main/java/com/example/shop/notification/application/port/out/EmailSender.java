package com.example.shop.notification.application.port.out;

public interface EmailSender {

    void send(Email email);

    record Email(String to, String subject, String body) {}
}
