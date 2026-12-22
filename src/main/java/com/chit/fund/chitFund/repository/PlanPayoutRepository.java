package com.chit.fund.chitFund.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.chit.fund.chitFund.domain.PlanPayout;
import com.chit.fund.chitFund.domain.PlanPayoutId;

public interface PlanPayoutRepository extends JpaRepository<PlanPayout, PlanPayoutId> {
}
