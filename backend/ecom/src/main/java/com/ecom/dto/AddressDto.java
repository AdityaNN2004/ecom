package com.ecom.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AddressDto {
    public AddressDto() {}
    @NotBlank private String houseNo;
    @NotBlank private String street;
    @NotBlank private String city;
    @NotBlank private String state;
    @NotBlank private String country;
    @NotBlank @Pattern(regexp = "\\d{5,6}") private String zipcode;
    private String label;
    private boolean isDefault;
} 