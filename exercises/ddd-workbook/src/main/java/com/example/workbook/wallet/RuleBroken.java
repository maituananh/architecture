package com.example.workbook.wallet;

/** Một luật nghiệp vụ từ chối việc đang xin. Câu báo bắt đầu bằng mã luật, như "L1: ...". */
public class RuleBroken extends RuntimeException {

    public RuleBroken(String message) {
        super(message);
    }
}
