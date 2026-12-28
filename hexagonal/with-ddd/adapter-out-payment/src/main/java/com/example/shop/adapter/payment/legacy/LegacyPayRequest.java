package com.example.shop.adapter.payment.legacy;

/** Yêu cầu thu tiền theo đúng cách LegacyPay đặt tên. */
record LegacyPayRequest(String merchRef, String amt, String cardTkn) {}
