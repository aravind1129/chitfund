package com.chit.fund.chitFund.dto;

import java.time.LocalDate;
import java.util.List;

public record GroupDetail(Long groupId, String name, String planName, LocalDate startDate,
        List<MemberView> members, List<MyMonthRow> myMonths,
        List<MonthProgress> progress) {
}
