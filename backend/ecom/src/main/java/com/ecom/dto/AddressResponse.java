package com.ecom.dto;

public record AddressResponse(
        Long id,
        String houseNo,
        String street,
        String city,
        String state,
        String country,
        String zipcode,
        String label,
        boolean isDefault
) {}