package com.example.shop.adapters.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

/** Phiếu nhập kho. */
public record ReceiveStockRequest(@NotNull @Size(min = 1, max = 100) List<@NotNull @Valid Item> items) {

    public record Item(
            @NotNull @Pattern(regexp = SkuFormat.REGEX, message = SkuFormat.MESSAGE) String sku,
            @NotNull @Min(1) @Max(1_000_000) Integer quantity) {}
}
