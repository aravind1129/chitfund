package com.chit.fund.chitFund.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record PayoutInput(@Min(1) int monthNo,
        @NotNull @DecimalMin("0.01") BigDecimal amount) {
}
