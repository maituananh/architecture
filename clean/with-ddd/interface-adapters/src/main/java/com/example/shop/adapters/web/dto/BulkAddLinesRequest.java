package com.example.shop.adapters.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record BulkAddLinesRequest(
        @NotNull @Size(min = 1, max = 100) List<@NotNull @Valid AddLineRequest> lines) {}
