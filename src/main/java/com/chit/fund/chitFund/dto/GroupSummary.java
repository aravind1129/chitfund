package com.chit.fund.chitFund.dto;

import java.time.LocalDate;

public record GroupSummary(Long id, String name, String planName, LocalDate startDate) {
}
