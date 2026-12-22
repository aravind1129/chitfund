package com.chit.fund.chitFund.dto;

public record AdminSummary(long activeGroups, long completedGroups, long cancelledGroups,
        long plans, long members) {
}
