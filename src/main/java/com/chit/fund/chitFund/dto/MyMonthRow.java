package com.chit.fund.chitFund.dto;

import com.chit.fund.chitFund.domain.PaymentStatus;
import java.math.BigDecimal;
import java.time.LocalDate;

public record MyMonthRow(Integer monthNo, LocalDate dueDate, BigDecimal payoutAmount,
        Long paymentId, PaymentStatus status,
        BigDecimal amountDue, BigDecimal amountPaid, LocalDate paidOn) {
}
