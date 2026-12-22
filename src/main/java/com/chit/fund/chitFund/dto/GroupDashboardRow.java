package com.chit.fund.chitFund.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record GroupDashboardRow(Long groupId, String groupName, String planName,
        Integer monthNo, LocalDate dueDate,
        Long total, Long paid, BigDecimal collected) {
    public long pending() {
        return total - paid;
    }
}
