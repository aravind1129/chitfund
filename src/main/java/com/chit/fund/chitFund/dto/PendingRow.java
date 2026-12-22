package com.chit.fund.chitFund.dto;

import java.math.BigDecimal;

public record PendingRow(Long paymentId, String groupName, Integer monthNo, String memberName,
        String phone, BigDecimal amountDue, String utr) {
}