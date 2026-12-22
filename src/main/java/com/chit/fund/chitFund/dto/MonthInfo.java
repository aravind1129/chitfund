package com.chit.fund.chitFund.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MonthInfo(Integer monthNo, LocalDate dueDate, BigDecimal payoutAmount) {
}
