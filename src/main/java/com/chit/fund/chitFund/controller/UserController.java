package com.chit.fund.chitFund.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.chit.fund.chitFund.domain.AppUser;
import com.chit.fund.chitFund.dto.UserResponse;
import com.chit.fund.chitFund.expection.InvalidCredentialsException;
import com.chit.fund.chitFund.repository.AppUserRepository;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class UserController {

    private final AppUserRepository users;

    @GetMapping("/api/user")
    public UserResponse currentUser(@AuthenticationPrincipal Jwt jwt) {
        AppUser u = users.findById(Long.valueOf(jwt.getSubject()))
                .orElseThrow(InvalidCredentialsException::new);
        return UserResponse.from(u);
    }
}
