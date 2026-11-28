package com.ecom.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecom.dto.AddressRequest;
import com.ecom.dto.AddressResponse;
import com.ecom.entity.Address;
import com.ecom.entity.User;
import com.ecom.exception.AddressNotFoundException;
import com.ecom.repository.AddressRepository;
import com.ecom.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;
    private final UserService userService;

    @Override
    @Transactional(readOnly = true)
    public List<AddressResponse> listMine() {
        User me = userService.getCurrentUser();
        return addressRepository.findByUserIdOrderByIsDefaultDescIdAsc(me.getId())
                .stream().map(this::toResponse).toList();
    }

    @Override
    public AddressResponse add(AddressRequest req) {
        User me = userService.getCurrentUser();
        Address addr = new Address();
        copy(req, addr);

        boolean firstAddress = addressRepository.countByUserId(me.getId()) == 0;
        boolean makeDefault = req.isDefault() || firstAddress;
        addr.setDefault(makeDefault);

        me.addAddress(addr); // Sets both sides of the relationship
        Address saved = addressRepository.save(addr);

        if (makeDefault) {
            addressRepository.clearDefaultForUser(me.getId(), saved.getId());
        }
        return toResponse(saved);
    }

    @Override
    public AddressResponse update(Long id, AddressRequest req) {
        User me = userService.getCurrentUser();
        Address addr = addressRepository.findByIdAndUserId(id, me.getId())
                .orElseThrow(() -> new AddressNotFoundException(id));

        copy(req, addr);

        if (req.isDefault() && !addr.isDefault()) {
            addr.setDefault(true);
            addressRepository.clearDefaultForUser(me.getId(), addr.getId());
        }
        return toResponse(addr);
    }

    @Override
    public void delete(Long id) {
        User me = userService.getCurrentUser();
        Address addr = addressRepository.findByIdAndUserId(id, me.getId())
                .orElseThrow(() -> new AddressNotFoundException(id));

        boolean wasDefault = addr.isDefault();
        me.removeAddress(addr);
        addressRepository.delete(addr);

        // Promote the next oldest address to default if we deleted the default one
        if (wasDefault) {
            addressRepository.findByUserIdOrderByIsDefaultDescIdAsc(me.getId())
                    .stream().findFirst()
                    .ifPresent(next -> next.setDefault(true));
        }
    }

    @Override
    public void setDefault(Long id) {
        User me = userService.getCurrentUser();
        Address addr = addressRepository.findByIdAndUserId(id, me.getId())
                .orElseThrow(() -> new AddressNotFoundException(id));
        if (!addr.isDefault()) {
            addr.setDefault(true);
            addressRepository.clearDefaultForUser(me.getId(), addr.getId());
        }
    }

    private void copy(AddressRequest req, Address addr) {
        addr.setHouseNo(req.houseNo());
        addr.setStreet(req.street());
        addr.setCity(req.city());
        addr.setState(req.state());
        addr.setCountry(req.country());
        addr.setZipcode(req.zipcode());
        addr.setLabel(req.label());
    }

    private AddressResponse toResponse(Address a) {
        return new AddressResponse(a.getId(), a.getHouseNo(), a.getStreet(),
                a.getCity(), a.getState(), a.getCountry(), a.getZipcode(),
                a.getLabel(), a.isDefault());
    }
}