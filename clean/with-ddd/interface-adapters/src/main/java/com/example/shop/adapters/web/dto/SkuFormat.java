package com.example.shop.adapters.web.dto;

/** Định dạng SKU, dùng chung cho mọi request có SKU. */
final class SkuFormat {

    static final String REGEX = "[A-Z0-9-]{3,32}";
    static final String MESSAGE = "phải gồm 3 đến 32 ký tự A-Z, 0-9 hoặc dấu gạch ngang";

    private SkuFormat() {}
}
