package com.example.shop.adapter.payment.legacy;

/** Câu trả lời của LegacyPay. {@code trxNo} chỉ có khi {@code rspCd} là "00". */
record LegacyPayResponse(String rspCd, String trxNo) {}
