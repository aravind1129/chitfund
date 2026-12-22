package com.chit.fund.chitFund.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chit.fund.chitFund.domain.Plan;
import com.chit.fund.chitFund.domain.PlanPayout;
import com.chit.fund.chitFund.domain.PlanPayoutId;
import com.chit.fund.chitFund.dto.CreatePlanRequest;
import com.chit.fund.chitFund.dto.PayoutInput;
import com.chit.fund.chitFund.repository.PlanPayoutRepository;
import com.chit.fund.chitFund.repository.PlanRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PlanService {

    private final PlanRepository planRepository;
    private final PlanPayoutRepository payoutRepository;

    @Transactional
    public Long createPlan(CreatePlanRequest r) {
        // compareTo, NOT equals: 100000.0 and 100000.00 are different under
        // BigDecimal.equals
        BigDecimal expected = r.monthlyDue().multiply(BigDecimal.valueOf(r.membersCount()));
        if (expected.compareTo(r.potAmount()) != 0) {
            throw new IllegalArgumentException("Members x monthly due must equal the pot amount");
        }
        if (r.payouts().size() != r.durationMonths()) {
            throw new IllegalArgumentException(
                    "Payout schedule needs exactly " + r.durationMonths() + " rows");
        }
        Set<Integer> months = r.payouts().stream()
                .map(PayoutInput::monthNo).collect(Collectors.toSet());
        if (months.size() != r.durationMonths()
                || !months.containsAll(IntStream.rangeClosed(1, r.durationMonths()).boxed().toList())) {
            throw new IllegalArgumentException(
                    "Payout months must be 1 to " + r.durationMonths() + ", each exactly once");
        }

        Plan plan = new Plan();
        plan.setName(r.name().trim());
        plan.setPotAmount(r.potAmount());
        plan.setMembersCount(r.membersCount());
        plan.setDurationMonths(r.durationMonths());
        plan.setMonthlyDue(r.monthlyDue());
        planRepository.save(plan); // saved first, so plan.getId() exists

        List<PlanPayout> rows = new ArrayList<>();
        for (PayoutInput in : r.payouts()) {
            PlanPayoutId id = new PlanPayoutId();
            id.setPlanId(plan.getId());
            id.setMonthNo(in.monthNo());
            PlanPayout row = new PlanPayout();
            row.setId(id);
            row.setPlan(plan);
            row.setPayoutAmount(in.amount());
            rows.add(row);
        }
        payoutRepository.saveAll(rows);
        return plan.getId();
    }
}