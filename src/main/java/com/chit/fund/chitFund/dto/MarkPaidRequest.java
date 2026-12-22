package com.chit.fund.chitFund.dto;

import java.time.LocalDate;

import com.chit.fund.chitFund.domain.PaymentMode;

import jakarta.validation.constraints.NotNull;

public record MarkPaidRequest(@NotNull PaymentMode mode, String reference, LocalDate paidOn) {
}
