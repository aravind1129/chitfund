package com.chit.fund.chitFund.dto;

import jakarta.validation.constraints.NotBlank;

public record ResetRequest(@NotBlank String phone, @NotBlank String otp, @NotBlank String newPassword) {
}
