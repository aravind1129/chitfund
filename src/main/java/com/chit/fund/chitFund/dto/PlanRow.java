package com.chit.fund.chitFund.dto;

import java.math.BigDecimal;

public record PlanRow(Long id, String name, BigDecimal potAmount, Integer membersCount,
        Integer durationMonths, BigDecimal monthlyDue, Long groupCount) {
}
