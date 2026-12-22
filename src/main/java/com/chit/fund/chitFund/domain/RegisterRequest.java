package com.chit.fund.chitFund.domain;

import jakarta.validation.constraints.NotBlank;

public record RegisterRequest(@NotBlank String phone, @NotBlank String otp, @NotBlank String password) {
}