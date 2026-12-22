package com.chit.fund.chitFund.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.chit.fund.chitFund.domain.PaymentStatus;

public record Cell(Integer monthNo, Long paymentId, PaymentStatus status,
        BigDecimal amountDue, BigDecimal amountPaid, LocalDate paidOn) {
}
