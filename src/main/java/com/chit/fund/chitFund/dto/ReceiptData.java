package com.chit.fund.chitFund.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.chit.fund.chitFund.domain.PaymentMode;

public record ReceiptData(Long userId, String receiptNo, String groupName, String memberName,
        String phone, Integer monthNo, LocalDate dueDate, BigDecimal amountPaid,
        PaymentMode mode, String reference, LocalDate paidOn) {
}