package com.example.shop.adapters.web.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/** Giới hạn trên của số lượng do use case kiểm tra, vì phải tính cả số đã có trong đơn. */
public record AddLineRequest(
        @NotNull @Pattern(regexp = SkuFormat.REGEX, message = SkuFormat.MESSAGE) String sku,
        @NotNull @Min(1) Integer quantity) {}
