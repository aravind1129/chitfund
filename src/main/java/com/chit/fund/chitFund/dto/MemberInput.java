package com.chit.fund.chitFund.dto;

import jakarta.validation.constraints.NotBlank;

public record MemberInput(@NotBlank String name, @NotBlank String phone) {
}
