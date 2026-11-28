package com.ecom.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecom.dto.AddressDto;
import com.ecom.dto.UserDto;
import com.ecom.entity.Address;
import com.ecom.entity.User;
import com.ecom.exception.UserNotFoundException;
import com.ecom.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDto fetchUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User with ID " + id + " not found"));
        return mapToUserDto(user);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserDto> fetchAllUsers(Pageable pageable) {
         return userRepository.findByActiveTrue(pageable)   // ← property "active" must exist  // see note below
                .map(this::mapToUserDto);
    }

    @Override
    public UserDto updateUserDetails(Long id, UserDto userDto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User with ID " + id + " not found"));

        // Email is the JWT subject; changing it invalidates the caller's token.
        // A dedicated change-email flow should re-issue the token.

        user.setFirstName(userDto.getFirstName());
        user.setMiddleName(userDto.getMiddleName());
        user.setLastName(userDto.getLastName());
        user.setPhoneNo(userDto.getPhoneNo());

        return mapToUserDto(user);      // dirty-checking flushes on commit — no save() needed
    }

    @Override
    @Transactional(readOnly = true)
    public User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException(email));
    }

    // ---------- mapping ----------

    private UserDto mapToUserDto(User user) {
        return new UserDto(
                String.valueOf(user.getId()),
                user.getFirstName(),
                user.getMiddleName(),
                user.getLastName(),
                user.getEmail(),
                user.getPhoneNo(),
                mapToAddressDto(user.getDefaultAddress()));   // ← the one-line change
    }

    private AddressDto mapToAddressDto(Address address) {
        if (address == null) return null;
        return new AddressDto(
                address.getHouseNo(),
                address.getStreet(),
                address.getCity(),
                address.getState(),
                address.getCountry(),
                address.getZipcode(),
                address.getLabel(),       // <-- ADD THIS
                address.isDefault()       // <-- ADD THIS
        );
    }
}