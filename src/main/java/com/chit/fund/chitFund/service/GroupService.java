package com.chit.fund.chitFund.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chit.fund.chitFund.domain.AppUser;
import com.chit.fund.chitFund.domain.ChitGroup;
import com.chit.fund.chitFund.domain.GroupMember;
import com.chit.fund.chitFund.domain.GroupMonth;
import com.chit.fund.chitFund.domain.Payment;
import com.chit.fund.chitFund.domain.Plan;
import com.chit.fund.chitFund.domain.PlanPayout;
import com.chit.fund.chitFund.domain.Role;
import com.chit.fund.chitFund.dto.CreateGroupRequest;
import com.chit.fund.chitFund.dto.GroupSummary;
import com.chit.fund.chitFund.dto.MemberInput;
import com.chit.fund.chitFund.repository.AppUserRepository;
import com.chit.fund.chitFund.repository.ChitGroupRepository;
import com.chit.fund.chitFund.repository.GroupMemberRepository;
import com.chit.fund.chitFund.repository.GroupMonthRepository;
import com.chit.fund.chitFund.repository.PaymentRepository;
import com.chit.fund.chitFund.repository.PlanRepository;
import com.chit.fund.chitFund.util.PhoneNumber;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GroupService {

    private final PlanRepository planRepository;
    private final AppUserRepository userRepository;
    private final ChitGroupRepository groupRepository;
    private final GroupMemberRepository memberRepository;
    private final GroupMonthRepository monthRepository;
    private final PaymentRepository paymentRepository;

    @Transactional
    public Long createGroup(CreateGroupRequest req) {
        Plan plan = planRepository.findWithPayoutsById(req.planId())
                .orElseThrow(() -> new IllegalArgumentException("Plan not found: " + req.planId()));

        if (req.members().size() != plan.getMembersCount()) {
            throw new IllegalArgumentException(
                    "This plan needs exactly " + plan.getMembersCount() + " members");
        }
        if (plan.getPayouts().size() != plan.getDurationMonths()) {
            throw new IllegalStateException("Plan payout schedule is incomplete");
        }

        // normalize phones and reject duplicates BEFORE touching the database
        Map<String, String> phoneToName = new LinkedHashMap<>();
        for (MemberInput m : req.members()) {
            String phone = PhoneNumber.normalize(m.phone());
            if (phoneToName.putIfAbsent(phone, m.name().trim()) != null) {
                throw new IllegalArgumentException("Duplicate phone number: " + phone);
            }
        }

        ChitGroup group = new ChitGroup();
        group.setPlan(plan);
        group.setName(req.name().trim());
        group.setStartDate(req.startDate());
        group.setDueDay(req.dueDay());
        groupRepository.save(group);

        // members: reuse an existing user for the phone, else create one with no
        // password
        List<GroupMember> members = new ArrayList<>();
        int slot = 1;
        for (Map.Entry<String, String> e : phoneToName.entrySet()) {
            AppUser user = userRepository.findByPhone(e.getKey())
                    .orElseGet(() -> userRepository.save(newMember(e.getKey(), e.getValue())));
            GroupMember gm = new GroupMember();
            gm.setChitGroup(group);
            gm.setUser(user);
            gm.setSlotNo(slot++);
            members.add(gm);
        }
        memberRepository.saveAll(members);

        // months from the plan's payout schedule, in month order
        List<PlanPayout> payouts = plan.getPayouts().stream()
                .sorted(Comparator.comparingInt(p -> p.getId().getMonthNo()))
                .toList();

        List<GroupMonth> months = new ArrayList<>();
        for (PlanPayout p : payouts) {
            GroupMonth gm = new GroupMonth();
            gm.setChitGroup(group);
            gm.setMonthNo(p.getId().getMonthNo());
            gm.setDueDate(req.startDate().plusMonths(p.getId().getMonthNo() - 1L)
                    .withDayOfMonth(req.dueDay()));
            gm.setPayoutAmount(p.getPayoutAmount());
            months.add(gm);
        }
        monthRepository.saveAll(months);

        // one payment row per month per member
        List<Payment> payments = new ArrayList<>();
        for (GroupMonth month : months) {
            for (GroupMember member : members) {
                Payment pay = new Payment();
                pay.setGroupMonth(month);
                pay.setGroupMember(member);
                pay.setAmountDue(plan.getMonthlyDue());
                payments.add(pay);
            }
        }
        paymentRepository.saveAll(payments);

        return group.getId();
    }

    @Transactional(readOnly = true)
    public List<GroupSummary> groupsForUser(Long userId) {
        return memberRepository.findGroupSummariesForUser(userId);
    }

    private AppUser newMember(String phone, String name) {
        AppUser u = new AppUser();
        u.setName(name);
        u.setPhone(phone);
        u.setRole(Role.MEMBER);
        u.setActive(true); // passwordHash and registeredAt stay null
        return u;
    }
}
