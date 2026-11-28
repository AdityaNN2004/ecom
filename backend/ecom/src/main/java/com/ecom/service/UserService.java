package com.ecom.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.ecom.dto.UserDto;
import com.ecom.entity.User;

public interface UserService {
    UserDto fetchUserById(Long id);
    Page<UserDto> fetchAllUsers(Pageable pageable);
    UserDto updateUserDetails(Long id, UserDto userDto);
    User getCurrentUser();
}