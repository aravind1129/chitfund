package com.chit.fund.chitFund.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.chit.fund.chitFund.dto.GroupDetail;
import com.chit.fund.chitFund.dto.GroupSummary;
import com.chit.fund.chitFund.service.DashboardService;
import com.chit.fund.chitFund.service.GroupService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/me")
@RequiredArgsConstructor
public class MemberController {

    private final GroupService groupService;
    private final DashboardService dashboard;

    @GetMapping("/groups") // GET /api/me/groups
    public List<GroupSummary> myGroups(@AuthenticationPrincipal Jwt jwt) {
        return groupService.groupsForUser(Long.valueOf(jwt.getSubject()));
    }

    @GetMapping("/groups/{groupId}") // GET /api/me/groups/{id}
    public GroupDetail myGroup(@PathVariable Long groupId, @AuthenticationPrincipal Jwt jwt) {
        return dashboard.memberGroupDetail(groupId, Long.valueOf(jwt.getSubject()));
    }
}
