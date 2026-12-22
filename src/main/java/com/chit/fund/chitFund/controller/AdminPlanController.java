package com.chit.fund.chitFund.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.chit.fund.chitFund.dto.CreatePlanRequest;
import com.chit.fund.chitFund.service.PlanService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin/plans")
@RequiredArgsConstructor
public class AdminPlanController {

    private final PlanService planService;

    @PostMapping
    public Map<String, Long> create(@Valid @RequestBody CreatePlanRequest r) {
        return Map.of("planId", planService.createPlan(r));
    }
}
