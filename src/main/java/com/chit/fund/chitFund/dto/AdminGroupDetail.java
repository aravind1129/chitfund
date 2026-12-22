package com.chit.fund.chitFund.dto;

import java.time.LocalDate;
import java.util.List;

import com.chit.fund.chitFund.domain.GroupStatus;

public record AdminGroupDetail(Long id, String name, String planName, GroupStatus status,
        LocalDate startDate, int dueDay,
        List<MonthInfo> months, List<MemberRow> members) {
}
