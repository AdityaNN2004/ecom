package com.ecom.service;

import java.util.List;
import com.ecom.dto.AddressRequest;
import com.ecom.dto.AddressResponse;

public interface AddressService {
    List<AddressResponse> listMine();
    AddressResponse add(AddressRequest req);
    AddressResponse update(Long id, AddressRequest req);
    void delete(Long id);
    void setDefault(Long id);
}