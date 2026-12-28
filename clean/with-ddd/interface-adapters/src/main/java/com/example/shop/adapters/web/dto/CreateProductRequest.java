package com.example.shop.adapters.web.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateProductRequest(
        @NotNull @Pattern(regexp = SkuFormat.REGEX, message = SkuFormat.MESSAGE) String sku,
        @NotBlank @Size(max = 200) String name,
        @NotNull @Min(1) @Max(1_000_000_000) Long price) {}
