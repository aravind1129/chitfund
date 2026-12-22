package com.chit.fund.chitFund.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chit.fund.chitFund.domain.ChitGroup;
import com.chit.fund.chitFund.domain.GroupMonth;
import com.chit.fund.chitFund.domain.PaymentStatus;
import com.chit.fund.chitFund.dto.GroupDashboardRow;
import com.chit.fund.chitFund.dto.GroupDetail;
import com.chit.fund.chitFund.dto.MonthDetail;
import com.chit.fund.chitFund.dto.PaymentRow;
import com.chit.fund.chitFund.expection.NotFoundException;
import com.chit.fund.chitFund.repository.ChitGroupRepository;
import com.chit.fund.chitFund.repository.GroupMemberRepository;
import com.chit.fund.chitFund.repository.GroupMonthRepository;
import com.chit.fund.chitFund.repository.PaymentRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");

    private final PaymentRepository paymentRepository;
    private final GroupMemberRepository memberRepository;
    private final GroupMonthRepository monthRepository;
    private final ChitGroupRepository groupRepository;

    @Transactional(readOnly = true)
    public List<GroupDashboardRow> adminDashboard() {
        return paymentRepository.findDashboardRows(LocalDate.now(IST));
    }

    @Transactional(readOnly = true)
    public MonthDetail monthDetail(Long groupId, int monthNo) {
        GroupMonth month = monthRepository.findByChitGroupIdAndMonthNo(groupId, monthNo)
                .orElseThrow(() -> new NotFoundException("Month not found"));
        List<PaymentRow> rows = paymentRepository.findMonthRows(groupId, monthNo);
        long paid = rows.stream().filter(r -> r.status() == PaymentStatus.PAID).count();
        BigDecimal collected = rows.stream().map(PaymentRow::amountPaid)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new MonthDetail(groupId, monthNo, month.getDueDate(), month.getPayoutAmount(),
                rows.size(), paid, collected, rows);
    }

    @Transactional(readOnly = true)
    public GroupDetail memberGroupDetail(Long groupId, Long userId) {
        if (!memberRepository.existsByChitGroupIdAndUserId(groupId, userId)) {
            throw new NotFoundException("Group not found"); // 404, not 403
        }
        ChitGroup g = groupRepository.findById(groupId)
                .orElseThrow(() -> new NotFoundException("Group not found"));
        return new GroupDetail(g.getId(), g.getName(), g.getPlan().getName(), g.getStartDate(),
                memberRepository.findMemberViews(groupId),
                paymentRepository.findMyMonths(groupId, userId),
                paymentRepository.findMonthProgress(groupId));
    }
}
