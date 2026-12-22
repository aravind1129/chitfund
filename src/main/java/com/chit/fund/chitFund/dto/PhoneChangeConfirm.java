package com.chit.fund.chitFund.dto;

import jakarta.validation.constraints.NotBlank;

public record PhoneChangeConfirm(@NotBlank String otp) {
}
