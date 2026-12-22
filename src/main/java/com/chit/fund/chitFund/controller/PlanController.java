package com.chit.fund.chitFund.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.chit.fund.chitFund.repository.PlanRepository;

@RestController
@Transactional(readOnly = true)
public class PlanController {

    @Autowired
    private PlanRepository planRepository;

    @GetMapping("/api/test/plans")
    public List<String> plans() {
        return planRepository.findAllWithPayouts().stream()
                .map(p -> p.getName() + " -> " + p.getPayouts().size() + " payouts")
                .toList();
    }

}
