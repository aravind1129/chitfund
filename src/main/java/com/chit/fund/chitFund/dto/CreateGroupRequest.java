package com.chit.fund.chitFund.dto;

import java.time.LocalDate;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record CreateGroupRequest(
        @NotNull Long planId,
        @NotBlank String name,
        @NotNull LocalDate startDate,
        @Min(1) @Max(28) int dueDay,
        @NotEmpty List<@Valid MemberInput> members) {
}
