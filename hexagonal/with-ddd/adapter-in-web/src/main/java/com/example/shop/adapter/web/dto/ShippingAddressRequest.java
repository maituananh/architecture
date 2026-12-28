package com.example.shop.adapter.web.dto;

import com.example.shop.ordering.domain.ShippingAddress;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ShippingAddressRequest(
        @NotBlank @Size(max = 100) String recipientName,
        @NotBlank @Size(max = 20) String phone,
        @NotBlank @Size(max = 200) String street,
        @NotBlank @Size(max = 100) String city) {

    public ShippingAddress toDomain() {
        return new ShippingAddress(recipientName, phone, street, city);
    }
}
