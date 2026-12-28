package com.example.shop.dto;

import com.example.shop.entity.ShippingAddress;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ShippingAddressDto(
        @NotBlank @Size(max = 100) String recipientName,
        @NotBlank @Size(max = 20) String phone,
        @NotBlank @Size(max = 200) String street,
        @NotBlank @Size(max = 100) String city) {

    static ShippingAddressDto from(ShippingAddress address) {
        return new ShippingAddressDto(
                address.recipientName(), address.phone(), address.street(), address.city());
    }

    public ShippingAddress toEntity() {
        return new ShippingAddress(recipientName, phone, street, city);
    }
}
