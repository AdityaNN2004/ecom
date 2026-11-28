package com.ecom.entity;

import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter @Setter @NoArgsConstructor
public class ShippingAddress {
    private String houseNo;
    private String street;
    private String city;
    private String state;
    private String country;
    private String zipcode;

    public static ShippingAddress from(Address a) {
        ShippingAddress s = new ShippingAddress();
        s.setHouseNo(a.getHouseNo());
        s.setStreet(a.getStreet());
        s.setCity(a.getCity());
        s.setState(a.getState());
        s.setCountry(a.getCountry());
        s.setZipcode(a.getZipcode());
        return s;
    }
}