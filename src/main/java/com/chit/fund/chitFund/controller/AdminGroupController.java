package com.chit.fund.chitFund.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.chit.fund.chitFund.dto.CreateGroupRequest;
import com.chit.fund.chitFund.service.GroupService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin/groups")
@RequiredArgsConstructor
public class AdminGroupController {

    private final GroupService groupService;

    @PostMapping // POST /api/admin/groups: create a group
    public Map<String, Long> create(@Valid @RequestBody CreateGroupRequest req) {
        return Map.of("groupId", groupService.createGroup(req));
    }
}