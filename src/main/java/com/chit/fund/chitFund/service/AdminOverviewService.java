package com.chit.fund.chitFund.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chit.fund.chitFund.domain.ChitGroup;
import com.chit.fund.chitFund.domain.GroupStatus;
import com.chit.fund.chitFund.domain.Role;
import com.chit.fund.chitFund.dto.AdminGroupDetail;
import com.chit.fund.chitFund.dto.AdminSummary;
import com.chit.fund.chitFund.dto.Cell;
import com.chit.fund.chitFund.dto.GroupRow;
import com.chit.fund.chitFund.dto.MemberRow;
import com.chit.fund.chitFund.dto.MonthInfo;
import com.chit.fund.chitFund.dto.PaymentCell;
import com.chit.fund.chitFund.dto.PlanRow;
import com.chit.fund.chitFund.dto.StatusCount;
import com.chit.fund.chitFund.expection.NotFoundException;
import com.chit.fund.chitFund.repository.AppUserRepository;
import com.chit.fund.chitFund.repository.ChitGroupRepository;
import com.chit.fund.chitFund.repository.GroupMonthRepository;
import com.chit.fund.chitFund.repository.PaymentRepository;
import com.chit.fund.chitFund.repository.PlanRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminOverviewService {

    private final ChitGroupRepository groupRepository;
    private final PlanRepository planRepository;
    private final AppUserRepository userRepository;
    private final PaymentRepository paymentRepository;
    private final GroupMonthRepository monthRepository;

    @Transactional(readOnly = true)
    public AdminSummary summary() {
        Map<GroupStatus, Long> m = groupRepository.countByStatus().stream()
                .collect(Collectors.toMap(StatusCount::status, StatusCount::count));
        return new AdminSummary(
                m.getOrDefault(GroupStatus.ACTIVE, 0L),
                m.getOrDefault(GroupStatus.COMPLETED, 0L),
                m.getOrDefault(GroupStatus.CANCELLED, 0L),
                planRepository.count(),
                userRepository.countByRole(Role.MEMBER));
    }

    @Transactional(readOnly = true)
    public List<PlanRow> plans() {
        return planRepository.findPlanRows();
    }

    @Transactional(readOnly = true)
    public List<GroupRow> groups(GroupStatus status) {
        List<GroupStatus> list = status == null ? List.of(GroupStatus.values()) : List.of(status);
        return groupRepository.findGroupRows(list);
    }

    @Transactional(readOnly = true)
    public AdminGroupDetail groupDetail(Long groupId) {
        ChitGroup g = groupRepository.findById(groupId)
                .orElseThrow(() -> new NotFoundException("Group not found"));

        List<MonthInfo> months = monthRepository.findByChitGroupIdOrderByMonthNo(groupId).stream()
                .map(m -> new MonthInfo(m.getMonthNo(), m.getDueDate(), m.getPayoutAmount()))
                .toList();

        Map<Integer, MemberRow> bySlot = new LinkedHashMap<>();
        for (PaymentCell c : paymentRepository.findAllCells(groupId)) {
            bySlot.computeIfAbsent(c.slotNo(),
                    s -> new MemberRow(s, c.name(), c.phone(), new ArrayList<>()))
                    .cells().add(new Cell(c.monthNo(), c.paymentId(), c.status(),
                            c.amountDue(), c.amountPaid(), c.paidOn()));
        }
        return new AdminGroupDetail(g.getId(), g.getName(), g.getPlan().getName(), g.getStatus(),
                g.getStartDate(), g.getDueDay(), months, new ArrayList<>(bySlot.values()));
    }
}