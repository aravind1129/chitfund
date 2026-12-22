package com.chit.fund.chitFund.domain;

import jakarta.validation.constraints.NotBlank;

public record OtpRequest(@NotBlank String phone) {
}
