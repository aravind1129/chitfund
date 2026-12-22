package com.chit.fund.chitFund.dto;

import com.chit.fund.chitFund.domain.AppUser;
import com.chit.fund.chitFund.domain.Role;

public record UserResponse(Long id, String name, String phone, Role role) {

    public static UserResponse from(AppUser u) {
        return new UserResponse(u.getId(), u.getName(), u.getPhone(), u.getRole());
    }
}
