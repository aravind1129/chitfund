package com.chit.fund.chitFund.dto;

import com.chit.fund.chitFund.domain.PaymentStatus;
import java.math.BigDecimal;
import java.time.LocalDate;

public record PaymentRow(Long paymentId, String name, String phone, Integer slotNo,
        BigDecimal amountDue, BigDecimal amountPaid,
        PaymentStatus status, LocalDate paidOn) {
}
