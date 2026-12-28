package com.example.shop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ConfirmOrderRequest(@NotBlank @Size(max = 200) String paymentToken) {}
