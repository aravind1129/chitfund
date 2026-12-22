package com.chit.fund.chitFund.dto;

import java.time.LocalDate;

import com.chit.fund.chitFund.domain.GroupStatus;

public record GroupRow(Long id, String name, String planName, GroupStatus status, LocalDate startDate,
        Long memberCount, Long paidPayments, Long totalPayments) {
    public long unpaidPayments() {
        return totalPayments - paidPayments;
    }
}
