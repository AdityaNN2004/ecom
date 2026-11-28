package com.ecom.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecom.dto.UserDto;
import com.ecom.entity.User;
import com.ecom.entity.UserRole;
import com.ecom.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;   // ← no UserRepository

    @GetMapping                              // ← no "/" — maps to /api/users exactly
    @PreAuthorize("hasRole('ADMIN')")        // ← customer can't dump PII
    public ResponseEntity<Page<UserDto>> getAllUsers(Pageable pageable) {
        return ResponseEntity.ok(userService.fetchAllUsers(pageable));
    }

    @GetMapping("/me")                       // ← new; self-service
    public ResponseEntity<UserDto> getMe() {
        User me = userService.getCurrentUser();
        return ResponseEntity.ok(userService.fetchUserById(me.getId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDto> getUserById(@PathVariable Long id) {
        User me = userService.getCurrentUser();
        if (me.getRole() != UserRole.ADMIN && !me.getId().equals(id)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(userService.fetchUserById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserDto> update(@PathVariable Long id,
                                          @Valid @RequestBody UserDto dto) {
        User me = userService.getCurrentUser();
        if (me.getRole() != UserRole.ADMIN && !me.getId().equals(id)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(userService.updateUserDetails(id, dto));
    }
}