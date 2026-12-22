package com.chit.fund.chitFund.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.chit.fund.chitFund.domain.PaymentStatus;

public record PaymentCell(Integer slotNo, String name, String phone, Integer monthNo, Long paymentId,
        PaymentStatus status, BigDecimal amountDue, BigDecimal amountPaid, LocalDate paidOn) {
}