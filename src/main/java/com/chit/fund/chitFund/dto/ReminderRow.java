package com.chit.fund.chitFund.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReminderRow(Long paymentId, String phone, String name, String groupName,
        Integer monthNo, LocalDate dueDate, BigDecimal amountDue) {
}