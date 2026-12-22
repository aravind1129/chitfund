package com.chit.fund.chitFund.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;

public record CreatePlanRequest(
        @NotBlank String name,
        @NotNull @DecimalMin("0.01") BigDecimal potAmount,
        @Min(2) int membersCount,
        @Min(1) int durationMonths,
        @NotNull @DecimalMin("0.01") BigDecimal monthlyDue,
        @NotEmpty List<@Valid PayoutInput> payouts) {
}
