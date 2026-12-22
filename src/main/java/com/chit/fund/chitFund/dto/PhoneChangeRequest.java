package com.chit.fund.chitFund.dto;

import jakarta.validation.constraints.NotBlank;

public record PhoneChangeRequest(@NotBlank String currentPassword, @NotBlank String newPhone) {
}
