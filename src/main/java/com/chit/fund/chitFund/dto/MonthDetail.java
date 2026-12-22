package com.chit.fund.chitFund.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record MonthDetail(Long groupId, Integer monthNo, LocalDate dueDate,
        BigDecimal payoutAmount, int total, long paid,
        BigDecimal collected, List<PaymentRow> rows) {
    public long pending() {
        return total - paid;
    }
}
