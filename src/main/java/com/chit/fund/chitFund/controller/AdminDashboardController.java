package com.chit.fund.chitFund.controller;

import java.util.List;
import java.util.Map;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.chit.fund.chitFund.domain.GroupStatus;
import com.chit.fund.chitFund.dto.AdminGroupDetail;
import com.chit.fund.chitFund.dto.AdminSummary;
import com.chit.fund.chitFund.dto.GroupDashboardRow;
import com.chit.fund.chitFund.dto.GroupDetail;
import com.chit.fund.chitFund.dto.GroupRow;
import com.chit.fund.chitFund.dto.MonthDetail;
import com.chit.fund.chitFund.dto.PlanRow;
import com.chit.fund.chitFund.service.AdminOverviewService;
import com.chit.fund.chitFund.service.DashboardService;
import com.chit.fund.chitFund.service.ReminderService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final DashboardService dashboard;
    private final AdminOverviewService overview;
    private final ReminderService reminders;

    @GetMapping("/dashboard")
    public List<GroupDashboardRow> dashboard() {
        return dashboard.adminDashboard();
    }

    @GetMapping("/groups/{groupId}/months/{monthNo}")
    public MonthDetail month(@PathVariable Long groupId, @PathVariable int monthNo) {
        return dashboard.monthDetail(groupId, monthNo);
    }

    @GetMapping("/api/me/groups/{groupId}")
    public GroupDetail myGroup(@PathVariable Long groupId, @AuthenticationPrincipal Jwt jwt) {
        return dashboard.memberGroupDetail(groupId, Long.valueOf(jwt.getSubject()));
    }

    @GetMapping("/summary")
    public AdminSummary summary() {
        return overview.summary();
    }

    @GetMapping("/plans")
    public List<PlanRow> plans() {
        return overview.plans();
    }

    @GetMapping("/groups")
    public List<GroupRow> groups(@RequestParam(required = false) GroupStatus status) {
        return overview.groups(status);
    }

    @GetMapping("/groups/{groupId}")
    public AdminGroupDetail group(@PathVariable Long groupId) {
        return overview.groupDetail(groupId);
    }

    @PostMapping("/groups/{groupId}/months/{monthNo}/remind")
    public Map<String, Integer> remind(@PathVariable Long groupId, @PathVariable int monthNo) {
        return Map.of("sent", reminders.remindMonth(groupId, monthNo));
    }
}
