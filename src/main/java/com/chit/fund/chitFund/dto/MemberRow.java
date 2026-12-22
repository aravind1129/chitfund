package com.chit.fund.chitFund.dto;

import java.util.List;

public record MemberRow(Integer slotNo, String name, String phone, List<Cell> cells) {
}
